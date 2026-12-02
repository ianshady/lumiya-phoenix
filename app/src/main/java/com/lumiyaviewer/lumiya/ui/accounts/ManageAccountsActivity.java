package com.lumiyaviewer.lumiya.ui.accounts;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ThemedActivity;
import com.lumiyaviewer.lumiya.ui.grids.GridList;
import com.lumiyaviewer.lumiya.ui.grids.ManageGridsActivity;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ManageAccountsActivity.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0005\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u0004:\u0001.B\u0005¢\u0006\u0002\u0010\u0005J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\fH\u0002J\b\u0010\u0010\u001a\u00020\u000eH\u0016J\u0018\u0010\u0011\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00020\u0013H\u0016J\u0010\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0010\u0010\u0017\u001a\u00020\u00132\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\u0012\u0010\u001a\u001a\u00020\u000e2\b\u0010\u001b\u001a\u0004\u0018\u00010\u001cH\u0014J\"\u0010\u001d\u001a\u00020\u000e2\u0006\u0010\u001e\u001a\u00020\u001f2\u0006\u0010\u0015\u001a\u00020\u00162\b\u0010 \u001a\u0004\u0018\u00010!H\u0016J\u0010\u0010\"\u001a\u00020\u00132\u0006\u0010\u001e\u001a\u00020#H\u0016J,\u0010$\u001a\u00020\u000e2\n\u0010%\u001a\u0006\u0012\u0002\b\u00030&2\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010'\u001a\u00020(2\u0006\u0010)\u001a\u00020*H\u0016J\u0010\u0010+\u001a\u00020\u00132\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\b\u0010,\u001a\u00020\u000eH\u0014J\u0010\u0010-\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\fH\u0002R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082.¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006/"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/accounts/ManageAccountsActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/ThemedActivity;", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountEditDialog$OnAccountEditResultListener;", "Landroid/widget/AdapterView$OnItemClickListener;", "Landroid/view/View$OnClickListener;", "()V", "accountList", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList;", "adapter", "Lcom/lumiyaviewer/lumiya/ui/accounts/ManageAccountsActivity$AccountListAdapter;", "displayList", "", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;", "deleteAccount", "", "accountInfo", "onAccountEditCancelled", "onAccountEdited", "isNew", "", "onClick", "view", "Landroid/view/View;", "onContextItemSelected", "menuItem", "Landroid/view/MenuItem;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateContextMenu", "menu", "Landroid/view/ContextMenu;", "menuInfo", "Landroid/view/ContextMenu$ContextMenuInfo;", "onCreateOptionsMenu", "Landroid/view/Menu;", "onItemClick", "parent", "Landroid/widget/AdapterView;", "position", "", "id", "", "onOptionsItemSelected", "onResume", "showAccountDeleteDialog", "AccountListAdapter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ManageAccountsActivity extends ThemedActivity implements AccountEditDialog.OnAccountEditResultListener, AdapterView.OnItemClickListener, View.OnClickListener {
    private AccountList accountList;
    private AccountListAdapter adapter;
    private final List<AccountList.AccountInfo> displayList = new ArrayList();

    /* JADX INFO: compiled from: ManageAccountsActivity.kt */
    @Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u001b\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00020\u0006¢\u0006\u0002\u0010\u0007J\"\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0006\u0010\u0011\u001a\u00020\u0012J\u0006\u0010\u0013\u001a\u00020\u0012R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0014"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/accounts/ManageAccountsActivity$AccountListAdapter;", "Landroid/widget/ArrayAdapter;", "Lcom/lumiyaviewer/lumiya/ui/accounts/AccountList$AccountInfo;", "context", "Landroid/content/Context;", "list", "", "(Landroid/content/Context;Ljava/util/List;)V", "gridList", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList;", "getView", "Landroid/view/View;", "position", "", "convertView", "parent", "Landroid/view/ViewGroup;", "updateGridList", "", "updateList", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class AccountListAdapter extends ArrayAdapter<AccountList.AccountInfo> {
        private final GridList gridList;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public AccountListAdapter(Context context, List<AccountList.AccountInfo> list) {
            super(context, R.layout.account_list_item, list);
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(list, "list");
            this.gridList = new GridList(context);
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            String gridName;
            Intrinsics.checkNotNullParameter(parent, "parent");
            LayoutInflater inflater = LayoutInflater.from(getContext());
            View view = convertView == null ? inflater.inflate(R.layout.account_list_item, parent, false) : convertView;
            TextView nameView = (TextView) view.findViewById(R.id.accountNameTextView);
            TextView gridView = (TextView) view.findViewById(R.id.gridNameTextView);
            AccountList.AccountInfo item = getItem(position);
            if (item != null) {
                GridList.GridInfo gridInfo = this.gridList.getGridByUUID(item.getGridUUID());
                nameView.setText(item.getLoginName());
                if (gridInfo == null || (gridName = gridInfo.getGridName()) == null) {
                    gridName = "";
                }
                gridView.setText(gridName);
            }
            Intrinsics.checkNotNull(view);
            return view;
        }

        public final void updateGridList() {
            this.gridList.loadGrids();
        }

        public final void updateList() {
            notifyDataSetChanged();
        }
    }

    private final void deleteAccount(AccountList.AccountInfo accountInfo) {
        AccountList accountList = this.accountList;
        if (accountList != null) {
            accountList.deleteAccount(accountInfo);
        }
        AccountList accountList2 = this.accountList;
        if (accountList2 != null) {
            accountList2.savePreferences();
        }
        AccountList accountList3 = this.accountList;
        if (accountList3 != null) {
            accountList3.getAccountList(this.displayList);
        }
        AccountListAdapter accountListAdapter = this.adapter;
        if (accountListAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("adapter");
            accountListAdapter = null;
        }
        accountListAdapter.updateList();
    }

    private final void showAccountDeleteDialog(final AccountList.AccountInfo accountInfo) {
        new AlertDialog.Builder(this).setMessage(getString(R.string.account_delete_confirm_title)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.accounts.ManageAccountsActivity$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                ManageAccountsActivity.showAccountDeleteDialog$lambda$0(ManageAccountsActivity.this, accountInfo, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.accounts.ManageAccountsActivity$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        }).create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showAccountDeleteDialog$lambda$0(ManageAccountsActivity this$0, AccountList.AccountInfo accountInfo, DialogInterface dialog, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(accountInfo, "$accountInfo");
        dialog.dismiss();
        this$0.deleteAccount(accountInfo);
    }

    @Override // com.lumiyaviewer.lumiya.ui.accounts.AccountEditDialog.OnAccountEditResultListener
    public void onAccountEditCancelled() {
    }

    @Override // com.lumiyaviewer.lumiya.ui.accounts.AccountEditDialog.OnAccountEditResultListener
    public void onAccountEdited(AccountList.AccountInfo accountInfo, boolean isNew) {
        AccountList accountList;
        Intrinsics.checkNotNullParameter(accountInfo, "accountInfo");
        if (isNew && (accountList = this.accountList) != null) {
            accountList.addNewAccount(accountInfo);
        }
        AccountList accountList2 = this.accountList;
        if (accountList2 != null) {
            accountList2.savePreferences();
        }
        AccountList accountList3 = this.accountList;
        if (accountList3 != null) {
            accountList3.getAccountList(this.displayList);
        }
        AccountListAdapter accountListAdapter = this.adapter;
        if (accountListAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("adapter");
            accountListAdapter = null;
        }
        accountListAdapter.updateList();
        ListView listView = (ListView) findViewById(R.id.accountList);
        if (listView.getAdapter().getCount() > 0) {
            listView.setSelection(listView.getAdapter().getCount() - 1);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        if (view.getId() == R.id.add_new_account_button) {
            AccountEditDialog dialog = new AccountEditDialog(this, null);
            dialog.setOnAccountEditResultListener(this);
            dialog.show();
        }
    }

    @Override // android.app.Activity
    public boolean onContextItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        ContextMenu.ContextMenuInfo menuInfo = menuItem.getMenuInfo();
        AccountListAdapter accountListAdapter = null;
        AdapterView.AdapterContextMenuInfo info = menuInfo instanceof AdapterView.AdapterContextMenuInfo ? (AdapterView.AdapterContextMenuInfo) menuInfo : null;
        if (info == null) {
            return super.onContextItemSelected(menuItem);
        }
        AccountListAdapter accountListAdapter2 = this.adapter;
        if (accountListAdapter2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("adapter");
        } else {
            accountListAdapter = accountListAdapter2;
        }
        AccountList.AccountInfo item = accountListAdapter.getItem(info.position);
        if (item == null) {
            return super.onContextItemSelected(menuItem);
        }
        switch (menuItem.getItemId()) {
            case R.id.item_account_delete /* com.lumiyaviewer.lumiya.R.id.item_account_delete */:
                showAccountDeleteDialog(item);
                return true;
            case R.id.item_account_edit /* com.lumiyaviewer.lumiya.R.id.item_account_edit */:
                AccountEditDialog dialog = new AccountEditDialog(this, item);
                dialog.setOnAccountEditResultListener(this);
                dialog.show();
                return true;
            default:
                return super.onContextItemSelected(menuItem);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manage_accounts);
        this.accountList = new AccountList(this);
        AccountList accountList = this.accountList;
        if (accountList != null) {
            accountList.getAccountList(this.displayList);
        }
        this.adapter = new AccountListAdapter(this, this.displayList);
        ListView listView = (ListView) findViewById(R.id.accountList);
        AccountListAdapter accountListAdapter = this.adapter;
        if (accountListAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("adapter");
            accountListAdapter = null;
        }
        listView.setAdapter((ListAdapter) accountListAdapter);
        listView.setOnItemClickListener(this);
        findViewById(R.id.add_new_account_button).setOnClickListener(this);
        registerForContextMenu(listView);
    }

    @Override // android.app.Activity, android.view.View.OnCreateContextMenuListener
    public void onCreateContextMenu(ContextMenu menu, View view, ContextMenu.ContextMenuInfo menuInfo) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(view, "view");
        super.onCreateContextMenu(menu, view, menuInfo);
        getMenuInflater().inflate(R.menu.account_list_context_menu, menu);
    }

    @Override // android.app.Activity
    public boolean onCreateOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        getMenuInflater().inflate(R.menu.manage_accounts_menu, menu);
        return true;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        Intrinsics.checkNotNullParameter(view, "view");
        Object item = parent.getItemAtPosition(position);
        if (item instanceof AccountList.AccountInfo) {
            Intent intent = new Intent();
            intent.putExtra("selected_account", (Parcelable) item);
            setResult(-1, intent);
            finish();
        }
    }

    @Override // android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        if (menuItem.getItemId() == R.id.item_manage_grids) {
            startActivity(new Intent(this, (Class<?>) ManageGridsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        AccountListAdapter accountListAdapter = this.adapter;
        if (accountListAdapter == null) {
            Intrinsics.throwUninitializedPropertyAccessException("adapter");
            accountListAdapter = null;
        }
        accountListAdapter.updateGridList();
    }
}
