package com.lumiyaviewer.lumiya.ui.login;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.text.method.SingleLineTransformationMethod;
import android.text.style.URLSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.InputMethodManager;
import android.widget.Adapter;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.PreferenceManager;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GridConnectionService;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLGridConnection;
import com.lumiyaviewer.lumiya.slproto.SLURL;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuth;
import com.lumiyaviewer.lumiya.slproto.auth.SLAuthParams;
import com.lumiyaviewer.lumiya.slproto.events.SLLoginResultEvent;
import com.lumiyaviewer.lumiya.slproto.events.SLReconnectingEvent;
import com.lumiyaviewer.lumiya.ui.accounts.AccountList;
import com.lumiyaviewer.lumiya.ui.accounts.ManageAccountsActivity;
import com.lumiyaviewer.lumiya.ui.chat.ChatNewActivity;
import com.lumiyaviewer.lumiya.ui.common.ThemedActivity;
import com.lumiyaviewer.lumiya.ui.grids.GridEditDialog;
import com.lumiyaviewer.lumiya.ui.grids.GridList;
import com.lumiyaviewer.lumiya.ui.grids.ManageGridsActivity;
import com.lumiyaviewer.lumiya.ui.settings.SettingsActivity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Regex;

/* JADX INFO: compiled from: LoginActivity.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000¨\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\r\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u000f\n\u0002\u0010\u000e\n\u0002\b\n\b\u0016\u0018\u0000 Y2\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u0004:\u0001YB\u0005¢\u0006\u0002\u0010\u0005J\b\u0010\u001b\u001a\u00020\u001cH\u0002J\b\u0010\u001d\u001a\u00020\u001cH\u0002J\u0012\u0010\u001e\u001a\u00020\u001c2\b\u0010\u001f\u001a\u0004\u0018\u00010 H\u0016J*\u0010!\u001a\u00020\u001c2\b\u0010\"\u001a\u0004\u0018\u00010#2\u0006\u0010$\u001a\u00020\u00142\u0006\u0010%\u001a\u00020\u00142\u0006\u0010&\u001a\u00020\u0014H\u0016J\b\u0010'\u001a\u00020\u001cH\u0002J\u0010\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020\u0014H\u0016J\b\u0010+\u001a\u00020\tH\u0002J\b\u0010,\u001a\u00020\u000eH\u0002J\u0010\u0010-\u001a\u00020\u001c2\u0006\u0010.\u001a\u00020/H\u0007J\u0010\u00100\u001a\u00020\u001c2\u0006\u00101\u001a\u000202H\u0007J\b\u00103\u001a\u00020\u001cH\u0002J\"\u00104\u001a\u00020\u001c2\u0006\u00105\u001a\u00020\u00142\u0006\u00106\u001a\u00020\u00142\b\u00107\u001a\u0004\u0018\u00010\u0012H\u0014J\u0012\u00108\u001a\u00020\u001c2\b\u00109\u001a\u0004\u0018\u00010:H\u0016J\u0012\u0010;\u001a\u00020\u001c2\b\u0010<\u001a\u0004\u0018\u00010=H\u0014J\u0010\u0010>\u001a\u00020\t2\u0006\u0010?\u001a\u00020@H\u0016J\u0018\u0010A\u001a\u00020\u001c2\u0006\u0010B\u001a\u00020\u000e2\u0006\u0010C\u001a\u00020\tH\u0016J\u0010\u0010D\u001a\u00020\u001c2\u0006\u0010B\u001a\u00020\u000eH\u0016J\b\u0010E\u001a\u00020\u001cH\u0016J\u0010\u0010F\u001a\u00020\t2\u0006\u0010G\u001a\u00020\u001aH\u0016J\b\u0010H\u001a\u00020\u001cH\u0014J\b\u0010I\u001a\u00020\u001cH\u0014J\b\u0010J\u001a\u00020\u001cH\u0014J*\u0010K\u001a\u00020\u001c2\b\u0010\"\u001a\u0004\u0018\u00010#2\u0006\u0010$\u001a\u00020\u00142\u0006\u0010%\u001a\u00020\u00142\u0006\u0010&\u001a\u00020\u0014H\u0016J\b\u0010L\u001a\u00020\tH\u0002J\b\u0010M\u001a\u00020\u001cH\u0002J\u0012\u0010N\u001a\u00020\u001c2\b\u0010O\u001a\u0004\u0018\u00010PH\u0002J\u0010\u0010Q\u001a\u00020\u001c2\u0006\u0010R\u001a\u00020\tH\u0002J\u0010\u0010S\u001a\u00020\u001c2\u0006\u0010T\u001a\u00020\u0016H\u0002J\u0010\u0010U\u001a\u00020\u001c2\u0006\u0010V\u001a\u00020\u0012H\u0002J\b\u0010W\u001a\u00020\u001cH\u0002J\b\u0010X\u001a\u00020\u001cH\u0002R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000e0\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u001a0\u0019X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006Z"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/login/LoginActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/ThemedActivity;", "Landroid/view/View$OnClickListener;", "Landroid/text/TextWatcher;", "Lcom/lumiyaviewer/lumiya/ui/grids/GridEditDialog$OnGridEditResultListener;", "()V", "accountList", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList;", "enableAutoClear", "", "gridDisplayAdapter", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridArrayAdapter;", "gridDisplayList", "", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;", "gridList", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList;", "lastLoginIntent", "Landroid/content/Intent;", "lastSelectedGrid", "", "lastSelectedGridUUID", "Ljava/util/UUID;", "loggingIn", "menuItems", "Lcom/google/common/collect/ImmutableList;", "Landroid/view/MenuItem;", "CheckTOSAndLogin", "", "DoLogin", "afterTextChanged", "editable", "Landroid/text/Editable;", "beforeTextChanged", "charSequence", "", "i", "i2", "i3", "checkIfGridAvailable", "getPreferences", "Landroid/content/SharedPreferences;", "mode", "getSaveUserName", "getSelectedGrid", "handleLoginResult", "loginResultEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLLoginResultEvent;", "handleReconnectingEvent", "reconnectingEvent", "Lcom/lumiyaviewer/lumiya/slproto/events/SLReconnectingEvent;", "loadSavedLogin", "onActivityResult", "requestCode", "resultCode", "data", "onClick", "view", "Landroid/view/View;", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "onGridAdded", "gridInfo", "z", "onGridDeleted", "onGridEditCancelled", "onOptionsItemSelected", "menuItem", "onResume", "onStart", "onStop", "onTextChanged", "progressViewVisible", "setSelectedGrid", "showMfaPrompt", "message", "", "showProgressView", "show", "startChatActivity", "uuid", "startLogin", "intent", "updateConnectingStatus", "updateMenuItems", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LoginActivity extends ThemedActivity implements View.OnClickListener, TextWatcher, GridEditDialog.OnGridEditResultListener {
    private static final String KEY_CLIENT_ID = "client_id";
    private static final String KEY_LOGIN = "login";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_SAVE_PASSWORD = "save_password";
    private static final String KEY_SELECTED_GRID = "selected_grid";
    private static final String KEY_TOS_ACCEPTED = "tos_accepted";
    private AccountList accountList;
    private boolean enableAutoClear;
    private GridList.GridArrayAdapter gridDisplayAdapter;
    private final List<GridList.GridInfo> gridDisplayList = new ArrayList();
    private GridList gridList;
    private Intent lastLoginIntent;
    private int lastSelectedGrid;
    private UUID lastSelectedGridUUID;
    private boolean loggingIn;
    private ImmutableList<MenuItem> menuItems;

    public LoginActivity() {
        ImmutableList<MenuItem> immutableListOf = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        this.menuItems = immutableListOf;
    }

    private final void CheckTOSAndLogin() {
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            Object systemService = getSystemService("input_method");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.inputmethod.InputMethodManager");
            ((InputMethodManager) systemService).hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
        }
        SharedPreferences preferences = getPreferences(0);
        GridList.GridInfo selectedGrid = getSelectedGrid();
        if (preferences.getBoolean(KEY_TOS_ACCEPTED, false) || !selectedGrid.isLindenGrid()) {
            DoLogin();
        } else {
            startActivityForResult(new Intent(this, (Class<?>) TOSActivity.class), 5);
        }
    }

    private final void DoLogin() {
        boolean usingSaved;
        String str;
        String clientId;
        String loginStartLocation;
        SharedPreferences preferences = getPreferences(0);
        View viewFindViewById = findViewById(R.id.editUserName);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
        String editable = ((EditText) viewFindViewById).getText().toString();
        View viewFindViewById2 = findViewById(R.id.editPassword);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.EditText");
        String text2 = ((EditText) viewFindViewById2).getText().toString();
        GridList.GridInfo selectedGrid = getSelectedGrid();
        View viewFindViewById3 = findViewById(R.id.savePassword);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.CheckBox");
        boolean isChecked = ((CheckBox) viewFindViewById3).isChecked();
        String str3 = "";
        if (Intrinsics.areEqual(text2, getString(R.string.saved_password))) {
            /* BUILD 9.71: saved hash comes solely from the
             * encrypted AccountList; the duplicate
             * LoginActivity password pref is removed. */
            str3 = "";
            usingSaved = true;
        } else {
            usingSaved = false;
        }
        SLURL slurl = null;
        if (usingSaved) {
            AccountList accountList = this.accountList;
            if (accountList == null) {
                Intrinsics.throwUninitializedPropertyAccessException("accountList");
                accountList = null;
            }
            UUID gridUUID = selectedGrid.getGridUUID();
            Intrinsics.checkNotNull(gridUUID);
            AccountList.AccountInfo findAccount = accountList.findAccount(editable, gridUUID);
            if (findAccount != null && !Intrinsics.areEqual(findAccount.getPasswordHash(), "")) {
                str3 = findAccount.getPasswordHash();
            }
            Debug.Log("Login: using saved hash");
            str = str3;
        } else {
            str = SLAuth.INSTANCE.getPasswordHash(text2);
            Debug.Log("Login: not using saved hash");
        }
        this.enableAutoClear = false;
        if (isChecked) {
            View viewFindViewById4 = findViewById(R.id.editPassword);
            Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type android.widget.EditText");
            ((EditText) viewFindViewById4).setTransformationMethod(SingleLineTransformationMethod.getInstance());
            View viewFindViewById5 = findViewById(R.id.editPassword);
            Intrinsics.checkNotNull(viewFindViewById5, "null cannot be cast to non-null type android.widget.EditText");
            ((EditText) viewFindViewById5).setText(R.string.saved_password);
        } else {
            View viewFindViewById6 = findViewById(R.id.editPassword);
            Intrinsics.checkNotNull(viewFindViewById6, "null cannot be cast to non-null type android.widget.EditText");
            ((EditText) viewFindViewById6).setTransformationMethod(PasswordTransformationMethod.getInstance());
            View viewFindViewById7 = findViewById(R.id.editPassword);
            Intrinsics.checkNotNull(viewFindViewById7, "null cannot be cast to non-null type android.widget.EditText");
            ((EditText) viewFindViewById7).setText("");
        }
        this.enableAutoClear = true;
        String string2 = preferences.getString(KEY_CLIENT_ID, "");
        if (string2 == null) {
            string2 = "";
        }
        String string3 = string2;
        String string4 = PreferenceManager.getDefaultSharedPreferences(getBaseContext()).getString("start_location", "last");
        boolean saveUserName = getSaveUserName();
        boolean savePassword = isChecked ? saveUserName : false;
        SharedPreferences.Editor edit = preferences.edit();
        edit.putString(KEY_LOGIN, saveUserName ? editable : "");
        edit.putBoolean(KEY_SAVE_PASSWORD, isChecked);
        edit.remove(KEY_PASSWORD);
        if (Intrinsics.areEqual(string3, "")) {
            String clientId2 = UUID.randomUUID().toString();
            Intrinsics.checkNotNullExpressionValue(clientId2, "toString(...)");
            edit.putString(KEY_CLIENT_ID, clientId2);
            clientId = clientId2;
        } else {
            clientId = string3;
        }
        edit.putString(KEY_SELECTED_GRID, String.valueOf(selectedGrid.getGridUUID()));
        edit.apply();
        if (saveUserName) {
            AccountList accountList2 = this.accountList;
            if (accountList2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("accountList");
                accountList2 = null;
            }
            String str2 = savePassword ? str : "";
            UUID gridUUID2 = selectedGrid.getGridUUID();
            Intrinsics.checkNotNull(gridUUID2);
            accountList2.findOrAddAccount(editable, str2, gridUUID2);
        }
        try {
            Intent intent = getIntent();
            Intrinsics.checkNotNullExpressionValue(intent, "getIntent(...)");
            slurl = new SLURL(intent);
        } catch (Exception e) {
        }
        SLURL slurl2 = slurl;
        if (slurl2 == null || (loginStartLocation = slurl2.getLoginStartLocation()) == null) {
            loginStartLocation = string4;
        }
        Debug.Log("Start location (LoginActivity): " + loginStartLocation);
        Intent loginIntent = new Intent(this, (Class<?>) GridConnectionService.class);
        loginIntent.setAction(GridConnectionService.LOGIN_ACTION);
        loginIntent.putExtra(KEY_LOGIN, editable);
        loginIntent.putExtra(KEY_PASSWORD, str);
        loginIntent.putExtra(KEY_CLIENT_ID, clientId);
        loginIntent.putExtra("start_location", loginStartLocation);
        loginIntent.putExtra("login_url", selectedGrid.getLoginURL());
        loginIntent.putExtra("grid_name", selectedGrid.getGridName());
        loginIntent.putExtra(SLAuthParams.EXTRA_ALLOW_UNTRUSTED_CERTIFICATES, selectedGrid.getAllowUntrustedCertificates());
        startLogin(loginIntent);
    }

    private final void startLogin(Intent intent) {
        this.lastLoginIntent = intent;
        this.loggingIn = true;
        GridConnectionService.INSTANCE.startServiceCompat(this, intent);
        showProgressView(true);
        View viewFindViewById = findViewById(R.id.connect_status_text);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
        ((TextView) viewFindViewById).setText(R.string.status_logging_in);
    }

    private final void showMfaPrompt(String message) {
        String string;
        final Intent loginIntent = this.lastLoginIntent;
        if (loginIntent == null) {
            return;
        }
        View view = getLayoutInflater().inflate(R.layout.mfa_token_dialog, (ViewGroup) null);
        View viewFindViewById = view.findViewById(R.id.mfaTokenText);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
        final EditText tokenText = (EditText) viewFindViewById;
        View viewFindViewById2 = view.findViewById(R.id.mfaTokenMessage);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.TextView");
        TextView textView = (TextView) viewFindViewById2;
        if (Strings.isNullOrEmpty(message)) {
            string = getString(R.string.mfa_prompt_default_message);
        } else {
            string = message;
        }
        textView.setText(string);
        final AlertDialog dialog = new AlertDialog.Builder(this).setTitle(R.string.mfa_prompt_title).setView(view).setPositiveButton(R.string.mfa_prompt_continue, (DialogInterface.OnClickListener) null).setNegativeButton(R.string.cancel, (DialogInterface.OnClickListener) null).create();
        Intrinsics.checkNotNullExpressionValue(dialog, "create(...)");
        dialog.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.lumiyaviewer.lumiya.ui.login.LoginActivity$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                LoginActivity.showMfaPrompt$lambda$1(tokenText, dialog, LoginActivity.this, loginIntent, dialogInterface);
            }
        });
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showMfaPrompt$lambda$1(final EditText tokenText, final AlertDialog dialog, final LoginActivity this$0, final Intent loginIntent, DialogInterface it) {
        Intrinsics.checkNotNullParameter(tokenText, "$tokenText");
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(loginIntent, "$loginIntent");
        tokenText.requestFocus();
        dialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.login.LoginActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                LoginActivity.showMfaPrompt$lambda$1$lambda$0(tokenText, this$0, dialog, loginIntent, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showMfaPrompt$lambda$1$lambda$0(EditText tokenText, LoginActivity this$0, AlertDialog dialog, Intent loginIntent, View it) {
        Intrinsics.checkNotNullParameter(tokenText, "$tokenText");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(dialog, "$dialog");
        Intrinsics.checkNotNullParameter(loginIntent, "$loginIntent");
        String token = new Regex("\\s").replace(tokenText.getText().toString(), "");
        if (token.length() == 0) {
            tokenText.setError(this$0.getString(R.string.mfa_prompt_empty));
            return;
        }
        dialog.dismiss();
        Intent retry = new Intent(loginIntent);
        retry.putExtra(SLAuthParams.EXTRA_MFA_TOKEN, token);
        this$0.startLogin(retry);
    }

    private final void checkIfGridAvailable() {
        Debug.Log("LoginActivity: checking if grid is available");
        SLGridConnection gridConnection = GridConnectionService.INSTANCE.getGridConnection();
        SLGridConnection.ConnectionState connectionState = gridConnection.getConnectionState();
        UUID activeAgentUUID = gridConnection.getActiveAgentUUID();
        Debug.Log("LoginActivity: connectionState = " + connectionState);
        if (connectionState == SLGridConnection.ConnectionState.Connected && activeAgentUUID != null) {
            Debug.Log("LoginActivity: grid available and connected");
            startChatActivity(activeAgentUUID);
            finish();
            return;
        }
        updateConnectingStatus();
    }

    private final boolean getSaveUserName() {
        return !PreferenceManager.getDefaultSharedPreferences(getApplicationContext()).getBoolean("noSaveUserName", false);
    }

    private final GridList.GridInfo getSelectedGrid() {
        View viewFindViewById = findViewById(R.id.spinnerGrid);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.Spinner");
        Object selectedItem = ((Spinner) viewFindViewById).getSelectedItem();
        if (selectedItem instanceof GridList.GridInfo) {
            return (GridList.GridInfo) selectedItem;
        }
        GridList gridList = this.gridList;
        if (gridList == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gridList");
            gridList = null;
        }
        return gridList.getDefaultGrid();
    }

    private final void loadSavedLogin() {
        SharedPreferences preferences = getPreferences(0);
        if (getSaveUserName()) {
            /* BUILD 9.71: saved indicator from encrypted
             * AccountList lookup for the saved login+grid. */
            String string = "";
            try {
                String savedLogin = preferences.getString(KEY_LOGIN, "");
                String savedGrid = preferences.getString(KEY_SELECTED_GRID, "");
                if (this.accountList != null && savedLogin != null
                        && savedGrid != null && !savedGrid.isEmpty()) {
                    AccountList.AccountInfo found = this.accountList
                            .findAccount(savedLogin,
                                    UUID.fromString(savedGrid));
                    if (found != null) {
                        string = found.getPasswordHash();
                    }
                }
            } catch (Exception ignored) {
                string = "";
            }
            View viewFindViewById = findViewById(R.id.editUserName);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
            ((EditText) viewFindViewById).setText(preferences.getString(KEY_LOGIN, ""));
            View viewFindViewById2 = findViewById(R.id.savePassword);
            Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.CheckBox");
            ((CheckBox) viewFindViewById2).setChecked(preferences.getBoolean(KEY_SAVE_PASSWORD, true));
            if (Intrinsics.areEqual(string, "")) {
                View viewFindViewById3 = findViewById(R.id.editPassword);
                Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.EditText");
                ((EditText) viewFindViewById3).setTransformationMethod(PasswordTransformationMethod.getInstance());
                View viewFindViewById4 = findViewById(R.id.editPassword);
                Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type android.widget.EditText");
                ((EditText) viewFindViewById4).setText("");
            } else {
                View viewFindViewById5 = findViewById(R.id.editPassword);
                Intrinsics.checkNotNull(viewFindViewById5, "null cannot be cast to non-null type android.widget.EditText");
                ((EditText) viewFindViewById5).setTransformationMethod(SingleLineTransformationMethod.getInstance());
                View viewFindViewById6 = findViewById(R.id.editPassword);
                Intrinsics.checkNotNull(viewFindViewById6, "null cannot be cast to non-null type android.widget.EditText");
                ((EditText) viewFindViewById6).setText(R.string.saved_password);
            }
        } else {
            View viewFindViewById7 = findViewById(R.id.editUserName);
            Intrinsics.checkNotNull(viewFindViewById7, "null cannot be cast to non-null type android.widget.EditText");
            ((EditText) viewFindViewById7).setText("");
            View viewFindViewById8 = findViewById(R.id.editPassword);
            Intrinsics.checkNotNull(viewFindViewById8, "null cannot be cast to non-null type android.widget.EditText");
            ((EditText) viewFindViewById8).setTransformationMethod(PasswordTransformationMethod.getInstance());
            View viewFindViewById9 = findViewById(R.id.editPassword);
            Intrinsics.checkNotNull(viewFindViewById9, "null cannot be cast to non-null type android.widget.EditText");
            ((EditText) viewFindViewById9).setText("");
        }
        this.enableAutoClear = true;
    }

    private final boolean progressViewVisible() {
        View view = findViewById(R.id.login_progress_layout);
        return view != null && view.getVisibility() == 0;
    }

    private final void setSelectedGrid() {
        try {
            String string = getPreferences(0).getString(KEY_SELECTED_GRID, "");
            if (Intrinsics.areEqual(string, "")) {
                return;
            }
            GridList gridList = this.gridList;
            if (gridList == null) {
                Intrinsics.throwUninitializedPropertyAccessException("gridList");
                gridList = null;
            }
            int gridIndex = gridList.getGridIndex(UUID.fromString(string));
            View viewFindViewById = findViewById(R.id.spinnerGrid);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.Spinner");
            ((Spinner) viewFindViewById).setSelection(gridIndex);
            this.lastSelectedGrid = gridIndex;
            View viewFindViewById2 = findViewById(R.id.spinnerGrid);
            Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.Spinner");
            Object selectedItem = ((Spinner) viewFindViewById2).getSelectedItem();
            if (selectedItem instanceof GridList.GridInfo) {
                this.lastSelectedGridUUID = ((GridList.GridInfo) selectedItem).getGridUUID();
            }
        } catch (Exception e) {
        }
    }

    private final void showProgressView(boolean show) {
        View progressLayout = findViewById(R.id.login_progress_layout);
        View rootView = findViewById(R.id.login_root_view);
        if (progressLayout != null && rootView != null) {
            progressLayout.setVisibility(show ? 0 : 8);
            rootView.setVisibility(show ? 8 : 0);
        }
        updateMenuItems();
    }

    private final void startChatActivity(UUID uuid) {
        Intent intent = new Intent(this, (Class<?>) ChatNewActivity.class);
        intent.addFlags(67108864);
        intent.putExtra("activeAgentUUID", uuid.toString());
        startActivity(intent);
    }

    private final void updateConnectingStatus() {
        boolean loggingIn = this.loggingIn;
        SLGridConnection gridConnection = GridConnectionService.INSTANCE.getGridConnection();
        if (!loggingIn && gridConnection.getConnectionState() == SLGridConnection.ConnectionState.Connecting) {
            showProgressView(true);
            if (gridConnection.getIsReconnecting()) {
                View viewFindViewById = findViewById(R.id.connect_status_text);
                Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
                ((TextView) viewFindViewById).setText(getString(R.string.status_reconnecting, new Object[]{Integer.valueOf(gridConnection.getReconnectAttempts())}));
                loggingIn = true;
            } else {
                View viewFindViewById2 = findViewById(R.id.connect_status_text);
                Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.TextView");
                ((TextView) viewFindViewById2).setText(R.string.status_logging_in);
                loggingIn = true;
            }
        }
        if (loggingIn) {
            return;
        }
        showProgressView(false);
    }

    private final void updateMenuItems() {
        boolean visible = !progressViewVisible();
        UnmodifiableIterator<MenuItem> it = this.menuItems.iterator();
        while (it.hasNext()) {
            MenuItem item = it.next();
            item.setVisible(visible);
        }
    }

    @Override // android.text.TextWatcher
    public void afterTextChanged(Editable editable) {
    }

    @Override // android.text.TextWatcher
    public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        if (this.enableAutoClear) {
            View viewFindViewById = findViewById(R.id.editPassword);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
            EditText editText = (EditText) viewFindViewById;
            if (Intrinsics.areEqual(editText.getText().toString(), getString(R.string.saved_password))) {
                this.enableAutoClear = false;
                editText.setText("");
                editText.setTransformationMethod(PasswordTransformationMethod.getInstance());
                this.enableAutoClear = true;
            }
        }
    }

    @Override // android.text.TextWatcher
    public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
    }

    @Override // android.app.Activity
    public SharedPreferences getPreferences(int mode) {
        SharedPreferences sharedPreferences = getSharedPreferences("LoginActivity", mode);
        Intrinsics.checkNotNullExpressionValue(sharedPreferences, "getSharedPreferences(...)");
        return sharedPreferences;
    }

    @EventHandler
    public final void handleLoginResult(SLLoginResultEvent loginResultEvent) {
        String str;
        Intrinsics.checkNotNullParameter(loginResultEvent, "loginResultEvent");
        this.loggingIn = false;
        Debug.Printf("LoginProgressActivity: result.success = %b", Boolean.valueOf(loginResultEvent.success));
        if (loginResultEvent.success) {
            UUID uuid = loginResultEvent.activeAgentUUID;
            Intrinsics.checkNotNull(uuid);
            startChatActivity(uuid);
            finish();
            return;
        }
        if (loginResultEvent.mfaRequired && !isFinishing()) {
            showProgressView(false);
            showMfaPrompt(loginResultEvent.message);
            return;
        }
        if (!isFinishing() && progressViewVisible()) {
            if (Strings.isNullOrEmpty(loginResultEvent.message)) {
                str = "Login to Second Life has failed.";
            } else {
                str = loginResultEvent.message;
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Login failed");
            builder.setMessage(str);
            builder.setCancelable(true);
            builder.create().show();
        }
        showProgressView(false);
    }

    @EventHandler
    public final void handleReconnectingEvent(SLReconnectingEvent reconnectingEvent) {
        Intrinsics.checkNotNullParameter(reconnectingEvent, "reconnectingEvent");
        updateConnectingStatus();
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        AccountList.AccountInfo accountInfo;
        super.onActivityResult(requestCode, resultCode, data);
        Debug.Log("LoginActivity: onActivityResult: requestCode = " + requestCode + ", resultCode = " + resultCode);
        if (data != null) {
            Debug.Log("LoginActivity: onActivityResult: data = " + data.getDataString() + ", " + data);
        } else {
            Debug.Log("LoginActivity: onActivityResult: data = null");
        }
        switch (requestCode) {
            case 3:
                if (resultCode == -1 && data != null && (accountInfo = (AccountList.AccountInfo) data.getParcelableExtra("selected_account")) != null) {
                    String passwordHash = accountInfo.getPasswordHash();
                    View viewFindViewById = findViewById(R.id.editUserName);
                    Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
                    ((EditText) viewFindViewById).setText(accountInfo.getLoginName());
                    View viewFindViewById2 = findViewById(R.id.savePassword);
                    Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.CheckBox");
                    ((CheckBox) viewFindViewById2).setChecked(!Intrinsics.areEqual(passwordHash, ""));
                    this.enableAutoClear = false;
                    if (Intrinsics.areEqual(passwordHash, "")) {
                        View viewFindViewById3 = findViewById(R.id.editPassword);
                        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.EditText");
                        ((EditText) viewFindViewById3).setTransformationMethod(PasswordTransformationMethod.getInstance());
                        View viewFindViewById4 = findViewById(R.id.editPassword);
                        Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type android.widget.EditText");
                        ((EditText) viewFindViewById4).setText("");
                    } else {
                        View viewFindViewById5 = findViewById(R.id.editPassword);
                        Intrinsics.checkNotNull(viewFindViewById5, "null cannot be cast to non-null type android.widget.EditText");
                        ((EditText) viewFindViewById5).setTransformationMethod(SingleLineTransformationMethod.getInstance());
                        View viewFindViewById6 = findViewById(R.id.editPassword);
                        Intrinsics.checkNotNull(viewFindViewById6, "null cannot be cast to non-null type android.widget.EditText");
                        ((EditText) viewFindViewById6).setText(R.string.saved_password);
                    }
                    this.enableAutoClear = true;
                    if (accountInfo.getGridUUID() != null) {
                        GridList gridList = this.gridList;
                        if (gridList == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("gridList");
                            gridList = null;
                        }
                        int gridIndex = gridList.getGridIndex(accountInfo.getGridUUID());
                        View viewFindViewById7 = findViewById(R.id.spinnerGrid);
                        Intrinsics.checkNotNull(viewFindViewById7, "null cannot be cast to non-null type android.widget.Spinner");
                        ((Spinner) viewFindViewById7).setSelection(gridIndex);
                        this.lastSelectedGrid = gridIndex;
                        View viewFindViewById8 = findViewById(R.id.spinnerGrid);
                        Intrinsics.checkNotNull(viewFindViewById8, "null cannot be cast to non-null type android.widget.Spinner");
                        Object selectedItem = ((Spinner) viewFindViewById8).getSelectedItem();
                        if (selectedItem instanceof GridList.GridInfo) {
                            this.lastSelectedGridUUID = ((GridList.GridInfo) selectedItem).getGridUUID();
                        }
                    }
                    SharedPreferences.Editor edit = getPreferences(0).edit();
                    edit.putString(KEY_LOGIN, accountInfo.getLoginName());
                    edit.putBoolean(KEY_SAVE_PASSWORD, true ^ Intrinsics.areEqual(passwordHash, ""));
                    edit.remove(KEY_PASSWORD);
                    if (accountInfo.getGridUUID() != null) {
                        edit.putString(KEY_SELECTED_GRID, String.valueOf(accountInfo.getGridUUID()));
                    }
                    edit.apply();
                    break;
                }
                break;
            case 5:
                if (resultCode == -1) {
                    SharedPreferences.Editor editor = getPreferences(0).edit();
                    editor.putBoolean(KEY_TOS_ACCEPTED, true);
                    editor.apply();
                    DoLogin();
                }
                break;
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Integer numValueOf = view != null ? Integer.valueOf(view.getId()) : null;
        if (numValueOf != null && numValueOf.intValue() == R.id.whatsnewText) {
            startActivity(new Intent(this, (Class<?>) WhatsNewActivity.class));
            return;
        }
        if (numValueOf != null && numValueOf.intValue() == R.id.buttonLogin) {
            CheckTOSAndLogin();
        } else if (numValueOf != null && numValueOf.intValue() == R.id.loginCancelButton) {
            this.loggingIn = false;
            GridConnectionService.INSTANCE.getGridConnection().CancelConnect();
            showProgressView(false);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        SLGridConnection gridConnection = GridConnectionService.INSTANCE.getGridConnection();
        SLGridConnection.ConnectionState connectionState = gridConnection.getConnectionState();
        UUID activeAgentUUID = gridConnection.getActiveAgentUUID();
        Debug.Log("LoginActivity: connectionState = " + connectionState);
        if (connectionState == SLGridConnection.ConnectionState.Connected && activeAgentUUID != null) {
            startChatActivity(activeAgentUUID);
            finish();
            return;
        }
        setContentView(R.layout.login);
        Debug.Log("LoginActivity: created.");
        this.gridList = new GridList(this);
        this.accountList = new AccountList(this);
        GridList gridList = this.gridList;
        if (gridList == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gridList");
            gridList = null;
        }
        gridList.getGridList(this.gridDisplayList, true);
        this.enableAutoClear = false;
        findViewById(R.id.buttonLogin).setOnClickListener(this);
        View viewFindViewById = findViewById(R.id.editPassword);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
        ((EditText) viewFindViewById).addTextChangedListener(this);
        loadSavedLogin();
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        spannableStringBuilder.append((CharSequence) getString(R.string.whatsnew_caption, new Object[]{LumiyaApp.INSTANCE.getAppVersion()}));
        spannableStringBuilder.setSpan(new URLSpan(""), 0, spannableStringBuilder.length(), 33);
        View viewFindViewById2 = findViewById(R.id.whatsnewText);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.TextView");
        ((TextView) viewFindViewById2).setText(spannableStringBuilder, TextView.BufferType.SPANNABLE);
        findViewById(R.id.whatsnewText).setClickable(true);
        findViewById(R.id.whatsnewText).setOnClickListener(this);
        this.gridDisplayAdapter = new GridList.GridArrayAdapter(this, this.gridDisplayList);
        View viewFindViewById3 = findViewById(R.id.spinnerGrid);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.Spinner");
        GridList.GridArrayAdapter gridArrayAdapter = this.gridDisplayAdapter;
        Intrinsics.checkNotNull(gridArrayAdapter, "null cannot be cast to non-null type android.widget.SpinnerAdapter");
        ((Spinner) viewFindViewById3).setAdapter((SpinnerAdapter) gridArrayAdapter);
        setSelectedGrid();
        View viewFindViewById4 = findViewById(R.id.spinnerGrid);
        Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type android.widget.Spinner");
        ((Spinner) viewFindViewById4).setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.lumiyaviewer.lumiya.ui.login.LoginActivity.onCreate.1
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                Adapter adapter;
                if (position != LoginActivity.this.lastSelectedGrid) {
                    Object item = (adapterView == null || (adapter = adapterView.getAdapter()) == null) ? null : adapter.getItem(position);
                    if (item instanceof GridList.GridInfo) {
                        if (((GridList.GridInfo) item).getLoginURL() != null) {
                            LoginActivity.this.lastSelectedGrid = position;
                            LoginActivity.this.lastSelectedGridUUID = ((GridList.GridInfo) item).getGridUUID();
                            return;
                        }
                        LoginActivity loginActivity = LoginActivity.this;
                        GridList gridList2 = LoginActivity.this.gridList;
                        if (gridList2 == null) {
                            Intrinsics.throwUninitializedPropertyAccessException("gridList");
                            gridList2 = null;
                        }
                        GridEditDialog gridEditDialog = new GridEditDialog(loginActivity, gridList2, null);
                        gridEditDialog.setOnGridEditResultListener(LoginActivity.this);
                        gridEditDialog.show();
                    }
                }
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> adapterView) {
            }
        });
        findViewById(R.id.whatsnewText).getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.lumiyaviewer.lumiya.ui.login.LoginActivity$$ExternalSyntheticLambda1
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public final void onGlobalLayout() {
                LoginActivity.onCreate$lambda$2(LoginActivity.this);
            }
        });
        checkIfGridAvailable();
        findViewById(R.id.loginCancelButton).setOnClickListener(this);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$2(LoginActivity this$0) {
        View viewFindViewById;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        View viewFindViewById2 = this$0.findViewById(R.id.login_spacer);
        boolean z = false;
        if ((viewFindViewById2 != null ? viewFindViewById2.getHeight() : 0) < 2) {
            View viewFindViewById3 = this$0.findViewById(R.id.whatsnewText);
            if (viewFindViewById3 != null && viewFindViewById3.getVisibility() == 8) {
                z = true;
            }
            if (!z && (viewFindViewById = this$0.findViewById(R.id.whatsnewText)) != null) {
                viewFindViewById.setVisibility(8);
            }
        }
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        getMenuInflater().inflate(R.menu.login_menu, menu);
        ImmutableList.Builder builder = ImmutableList.builder();
        builder.add(menu.findItem(R.id.item_manage_accounts));
        builder.add(menu.findItem(R.id.item_settings));
        builder.add(menu.findItem(R.id.item_manage_grids));
        builder.add(menu.findItem(R.id.item_show_password));
        ImmutableList<MenuItem> immutableListBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        this.menuItems = immutableListBuild;
        return true;
    }

    @Override // com.lumiyaviewer.lumiya.ui.grids.GridEditDialog.OnGridEditResultListener
    public void onGridAdded(GridList.GridInfo gridInfo, boolean z) {
        Intrinsics.checkNotNullParameter(gridInfo, "gridInfo");
        GridList gridList = null;
        if (z) {
            GridList gridList2 = this.gridList;
            if (gridList2 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("gridList");
                gridList2 = null;
            }
            gridList2.addNewGrid(gridInfo);
        }
        GridList gridList3 = this.gridList;
        if (gridList3 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gridList");
        } else {
            gridList = gridList3;
        }
        gridList.getGridList(this.gridDisplayList, true);
        GridList.GridArrayAdapter gridArrayAdapter = this.gridDisplayAdapter;
        if (gridArrayAdapter != null) {
            gridArrayAdapter.notifyDataSetChanged();
        }
        View viewFindViewById = findViewById(R.id.spinnerGrid);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.Spinner");
        int count = ((Spinner) viewFindViewById).getAdapter().getCount();
        if (count > 1) {
            View viewFindViewById2 = findViewById(R.id.spinnerGrid);
            Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.Spinner");
            ((Spinner) viewFindViewById2).setSelection(count - 2);
            this.lastSelectedGrid = count - 2;
            View viewFindViewById3 = findViewById(R.id.spinnerGrid);
            Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.Spinner");
            Object selectedItem = ((Spinner) viewFindViewById3).getSelectedItem();
            if (selectedItem instanceof GridList.GridInfo) {
                this.lastSelectedGridUUID = ((GridList.GridInfo) selectedItem).getGridUUID();
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.grids.GridEditDialog.OnGridEditResultListener
    public void onGridDeleted(GridList.GridInfo gridInfo) {
        Intrinsics.checkNotNullParameter(gridInfo, "gridInfo");
    }

    @Override // com.lumiyaviewer.lumiya.ui.grids.GridEditDialog.OnGridEditResultListener
    public void onGridEditCancelled() {
        View viewFindViewById = findViewById(R.id.spinnerGrid);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.Spinner");
        ((Spinner) viewFindViewById).setSelection(this.lastSelectedGrid);
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        switch (menuItem.getItemId()) {
            case R.id.item_manage_accounts /* com.lumiyaviewer.lumiya.R.id.item_manage_accounts */:
                startActivityForResult(new Intent(this, (Class<?>) ManageAccountsActivity.class), 3);
                return true;
            case R.id.item_manage_grids /* com.lumiyaviewer.lumiya.R.id.item_manage_grids */:
                startActivity(new Intent(this, (Class<?>) ManageGridsActivity.class));
                return true;
            case R.id.item_settings /* com.lumiyaviewer.lumiya.R.id.item_settings */:
                startActivity(new Intent(this, (Class<?>) SettingsActivity.class));
                return true;
            case R.id.item_show_password /* com.lumiyaviewer.lumiya.R.id.item_show_password */:
                View viewFindViewById = findViewById(R.id.editPassword);
                Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
                EditText editText = (EditText) viewFindViewById;
                editText.setTransformationMethod(SingleLineTransformationMethod.getInstance());
                editText.setInputType(145);
                return true;
            default:
                return super.onOptionsItemSelected(menuItem);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        Debug.Printf("LoginActivity: Resumed.", new Object[0]);
        checkIfGridAvailable();
        GridList gridList = this.gridList;
        AccountList accountList = null;
        if (gridList == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gridList");
            gridList = null;
        }
        gridList.loadGrids();
        GridList gridList2 = this.gridList;
        if (gridList2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("gridList");
            gridList2 = null;
        }
        gridList2.getGridList(this.gridDisplayList, true);
        GridList.GridArrayAdapter gridArrayAdapter = this.gridDisplayAdapter;
        if (gridArrayAdapter != null) {
            gridArrayAdapter.notifyDataSetChanged();
        }
        if (this.lastSelectedGridUUID != null) {
            View viewFindViewById = findViewById(R.id.spinnerGrid);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.Spinner");
            Spinner spinner = (Spinner) viewFindViewById;
            GridList gridList3 = this.gridList;
            if (gridList3 == null) {
                Intrinsics.throwUninitializedPropertyAccessException("gridList");
                gridList3 = null;
            }
            spinner.setSelection(gridList3.getGridIndex(this.lastSelectedGridUUID));
        }
        AccountList accountList2 = this.accountList;
        if (accountList2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("accountList");
        } else {
            accountList = accountList2;
        }
        accountList.loadAccounts();
        if (getSaveUserName()) {
            findViewById(R.id.savePassword).setEnabled(true);
            return;
        }
        View viewFindViewById2 = findViewById(R.id.editUserName);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.EditText");
        ((EditText) viewFindViewById2).setText("");
        View viewFindViewById3 = findViewById(R.id.editPassword);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.EditText");
        ((EditText) viewFindViewById3).setTransformationMethod(PasswordTransformationMethod.getInstance());
        View viewFindViewById4 = findViewById(R.id.editPassword);
        Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type android.widget.EditText");
        ((EditText) viewFindViewById4).setText("");
        findViewById(R.id.savePassword).setEnabled(false);
        View viewFindViewById5 = findViewById(R.id.savePassword);
        Intrinsics.checkNotNull(viewFindViewById5, "null cannot be cast to non-null type android.widget.CheckBox");
        ((CheckBox) viewFindViewById5).setChecked(false);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        checkIfGridAvailable();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
    }
}
