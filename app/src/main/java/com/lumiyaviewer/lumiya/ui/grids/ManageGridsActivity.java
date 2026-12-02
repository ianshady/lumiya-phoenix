package com.lumiyaviewer.lumiya.ui.grids;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.databinding.ManageGridsBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.ThemedActivity;
import java.util.ArrayList;
import java.util.List;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ManageGridsActivity.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u0003:\u0001,B\u0005¢\u0006\u0002\u0010\u0004J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000bH\u0002J\u0006\u0010\u0011\u001a\u00020\u000fJ\u0010\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\u0012\u0010\u0016\u001a\u00020\u000f2\b\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0014J\"\u0010\u0019\u001a\u00020\u000f2\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001d2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0016J\u0018\u0010 \u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000b2\u0006\u0010!\u001a\u00020\u0013H\u0016J\u0010\u0010\"\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u000bH\u0016J\b\u0010#\u001a\u00020\u000fH\u0016J0\u0010$\u001a\u00020\u000f2\f\u0010%\u001a\b\u0012\u0002\b\u0003\u0018\u00010&2\b\u0010'\u001a\u0004\u0018\u00010\u001d2\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020+H\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082.¢\u0006\u0002\n\u0000R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006-"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/grids/ManageGridsActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/ThemedActivity;", "Lcom/lumiyaviewer/lumiya/ui/grids/GridEditDialog$OnGridEditResultListener;", "Landroid/widget/AdapterView$OnItemClickListener;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/grids/ManageGridsActivity$GridListAdapter;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/ManageGridsBinding;", "displayList", "", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;", "gridList", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList;", "deleteGrid", "", "gridInfo", "onAddNewGridButton", "onContextItemSelected", "", "menuItem", "Landroid/view/MenuItem;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateContextMenu", "menu", "Landroid/view/ContextMenu;", "v", "Landroid/view/View;", "menuInfo", "Landroid/view/ContextMenu$ContextMenuInfo;", "onGridAdded", "z", "onGridDeleted", "onGridEditCancelled", "onItemClick", "parent", "Landroid/widget/AdapterView;", "view", "position", "", "id", "", "GridListAdapter", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ManageGridsActivity extends ThemedActivity implements GridEditDialog.OnGridEditResultListener, AdapterView.OnItemClickListener {
    private GridListAdapter adapter;
    private ManageGridsBinding binding;
    private final List<GridList.GridInfo> displayList = new ArrayList();
    private GridList gridList;

    /* JADX INFO: compiled from: ManageGridsActivity.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u001b\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00020\u0006¢\u0006\u0002\u0010\u0007J\"\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\t2\u0006\u0010\r\u001a\u00020\u000eH\u0016J\u0006\u0010\u000f\u001a\u00020\u0010¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/grids/ManageGridsActivity$GridListAdapter;", "Landroid/widget/ArrayAdapter;", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;", "context", "Landroid/content/Context;", "list", "", "(Landroid/content/Context;Ljava/util/List;)V", "getView", "Landroid/view/View;", "position", "", "convertView", "parent", "Landroid/view/ViewGroup;", "updateList", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class GridListAdapter extends ArrayAdapter<GridList.GridInfo> {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GridListAdapter(Context context, List<GridList.GridInfo> list) {
            super(context, R.layout.grid_list_item, list);
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(list, "list");
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            Intrinsics.checkNotNullParameter(parent, "parent");
            LayoutInflater from = LayoutInflater.from(getContext());
            View convertViewLocal = convertView;
            if (convertViewLocal == null) {
                convertViewLocal = from.inflate(R.layout.grid_list_item, parent, false);
            }
            Intrinsics.checkNotNull(convertViewLocal);
            View view = convertViewLocal;
            TextView textView = (TextView) view.findViewById(R.id.gridNameTextView);
            TextView textView2 = (TextView) view.findViewById(R.id.gridURLTextView);
            GridList.GridInfo item = getItem(position);
            if (item != null) {
                textView.setText(item.getGridName());
                textView2.setText(item.getLoginURL());
                view.findViewById(R.id.gridLockedIcon).setVisibility(item.isPredefinedGrid() ? 0 : 4);
            }
            return view;
        }

        public final void updateList() {
            super.notifyDataSetChanged();
        }
    }

    private final void deleteGrid(GridList.GridInfo gridInfo) {
        GridList gridList = this.gridList;
        Intrinsics.checkNotNull(gridList);
        gridList.deleteGrid(gridInfo);
        GridList gridList2 = this.gridList;
        Intrinsics.checkNotNull(gridList2);
        gridList2.getGridList(this.displayList);
        GridListAdapter gridListAdapter = this.adapter;
        Intrinsics.checkNotNull(gridListAdapter);
        gridListAdapter.updateList();
    }

    public final void onAddNewGridButton() {
        GridList gridList = this.gridList;
        Intrinsics.checkNotNull(gridList);
        GridEditDialog gridEditDialog = new GridEditDialog(this, gridList, null);
        gridEditDialog.setOnGridEditResultListener(this);
        gridEditDialog.show();
    }

    @Override // android.app.Activity
    public boolean onContextItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        GridListAdapter gridListAdapter = this.adapter;
        Intrinsics.checkNotNull(gridListAdapter);
        ContextMenu.ContextMenuInfo menuInfo = menuItem.getMenuInfo();
        Intrinsics.checkNotNull(menuInfo, "null cannot be cast to non-null type android.widget.AdapterView.AdapterContextMenuInfo");
        final GridList.GridInfo item = gridListAdapter.getItem(((AdapterView.AdapterContextMenuInfo) menuInfo).position);
        if (item != null) {
            switch (menuItem.getItemId()) {
                case R.id.item_grid_delete /* com.lumiyaviewer.lumiya.R.id.item_grid_delete */:
                    AlertDialog.Builder builder = new AlertDialog.Builder(this);
                    builder.setMessage(getString(R.string.grid_delete_confirm_title)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.grids.ManageGridsActivity$$ExternalSyntheticLambda0
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i) {
                            ManageGridsActivity.onContextItemSelected$lambda$0(ManageGridsActivity.this, item, dialogInterface, i);
                        }
                    }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.grids.ManageGridsActivity$$ExternalSyntheticLambda1
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.cancel();
                        }
                    });
                    builder.create().show();
                    return true;
                case R.id.item_grid_edit /* com.lumiyaviewer.lumiya.R.id.item_grid_edit */:
                    GridList gridList = this.gridList;
                    Intrinsics.checkNotNull(gridList);
                    GridEditDialog gridEditDialog = new GridEditDialog(this, gridList, item);
                    gridEditDialog.setOnGridEditResultListener(this);
                    gridEditDialog.show();
                    return true;
            }
        }
        return super.onContextItemSelected(menuItem);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onContextItemSelected$lambda$0(ManageGridsActivity this$0, GridList.GridInfo $gridInfo, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.dismiss();
        this$0.deleteGrid($gridInfo);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ManageGridsBinding currentBinding = ManageGridsBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(currentBinding, "inflate(...)");
        this.binding = currentBinding;
        setContentView(currentBinding.getRoot());
        this.gridList = new GridList(this);
        GridList gridList = this.gridList;
        Intrinsics.checkNotNull(gridList);
        gridList.getGridList(this.displayList);
        this.adapter = new GridListAdapter(this, this.displayList);
        currentBinding.gridList.setAdapter((ListAdapter) this.adapter);
        currentBinding.gridList.setOnItemClickListener(this);
        registerForContextMenu(currentBinding.gridList);
        currentBinding.addNewGridButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.grids.ManageGridsActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ManageGridsActivity.onCreate$lambda$2(ManageGridsActivity.this, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$2(ManageGridsActivity this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onAddNewGridButton();
    }

    @Override // android.app.Activity, android.view.View.OnCreateContextMenuListener
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(v, "v");
        super.onCreateContextMenu(menu, v, menuInfo);
        GridListAdapter gridListAdapter = this.adapter;
        Intrinsics.checkNotNull(gridListAdapter);
        Intrinsics.checkNotNull(menuInfo, "null cannot be cast to non-null type android.widget.AdapterView.AdapterContextMenuInfo");
        GridList.GridInfo item = gridListAdapter.getItem(((AdapterView.AdapterContextMenuInfo) menuInfo).position);
        if (item == null || item.isPredefinedGrid()) {
            return;
        }
        getMenuInflater().inflate(R.menu.grid_list_context_menu, menu);
    }

    @Override // com.lumiyaviewer.lumiya.ui.grids.GridEditDialog.OnGridEditResultListener
    public void onGridAdded(GridList.GridInfo gridInfo, boolean z) {
        Intrinsics.checkNotNullParameter(gridInfo, "gridInfo");
        if (z) {
            GridList gridList = this.gridList;
            Intrinsics.checkNotNull(gridList);
            gridList.addNewGrid(gridInfo);
        } else {
            GridList gridList2 = this.gridList;
            Intrinsics.checkNotNull(gridList2);
            gridList2.savePreferences();
        }
        GridList gridList3 = this.gridList;
        Intrinsics.checkNotNull(gridList3);
        gridList3.getGridList(this.displayList);
        GridListAdapter gridListAdapter = this.adapter;
        Intrinsics.checkNotNull(gridListAdapter);
        gridListAdapter.updateList();
        ManageGridsBinding manageGridsBinding = this.binding;
        if (manageGridsBinding == null) {
            Intrinsics.throwUninitializedPropertyAccessException("binding");
            manageGridsBinding = null;
        }
        ListView gridList4 = manageGridsBinding.gridList;
        Intrinsics.checkNotNullExpressionValue(gridList4, "gridList");
        if (gridList4.getAdapter().getCount() > 0) {
            gridList4.setSelection(gridList4.getAdapter().getCount() - 1);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.grids.GridEditDialog.OnGridEditResultListener
    public void onGridDeleted(GridList.GridInfo gridInfo) {
        Intrinsics.checkNotNullParameter(gridInfo, "gridInfo");
        deleteGrid(gridInfo);
    }

    @Override // com.lumiyaviewer.lumiya.ui.grids.GridEditDialog.OnGridEditResultListener
    public void onGridEditCancelled() {
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        GridList.GridInfo item;
        GridListAdapter currentAdapter = this.adapter;
        if (currentAdapter == null || (item = currentAdapter.getItem(position)) == null || item.isPredefinedGrid()) {
            return;
        }
        GridList gridList = this.gridList;
        Intrinsics.checkNotNull(gridList);
        GridEditDialog gridEditDialog = new GridEditDialog(this, gridList, item);
        gridEditDialog.setOnGridEditResultListener(this);
        gridEditDialog.show();
    }
}
