package com.lumiyaviewer.lumiya.ui.grids;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatDialog;
import com.lumiyaviewer.lumiya.phoenix.R;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GridEditDialog.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002:\u0001\u0015B\u001f\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u0010\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000fH\u0016J\u0012\u0010\u0010\u001a\u00020\r2\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0014J\b\u0010\u0013\u001a\u00020\rH\u0002J\u0010\u0010\u0014\u001a\u00020\r2\u0006\u0010\n\u001a\u00020\u000bH\u0016R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/grids/GridEditDialog;", "Landroidx/appcompat/app/AppCompatDialog;", "Landroid/view/View$OnClickListener;", "context", "Landroid/content/Context;", "gridList", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList;", "editGrid", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;", "(Landroid/content/Context;Lcom/lumiyaviewer/lumiya/ui/grids/GridList;Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;)V", "onGridEditResultListener", "Lcom/lumiyaviewer/lumiya/ui/grids/GridEditDialog$OnGridEditResultListener;", "onClick", "", "view", "Landroid/view/View;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "prepare", "setOnGridEditResultListener", "OnGridEditResultListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GridEditDialog extends AppCompatDialog implements View.OnClickListener {
    private final GridList.GridInfo editGrid;
    private final GridList gridList;
    private OnGridEditResultListener onGridEditResultListener;

    /* JADX INFO: compiled from: GridEditDialog.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\bf\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J\u0010\u0010\b\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\b\u0010\t\u001a\u00020\u0003H&¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/grids/GridEditDialog$OnGridEditResultListener;", "", "onGridAdded", "", "gridInfo", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;", "z", "", "onGridDeleted", "onGridEditCancelled", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnGridEditResultListener {
        void onGridAdded(GridList.GridInfo gridInfo, boolean z);

        void onGridDeleted(GridList.GridInfo gridInfo);

        void onGridEditCancelled();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public GridEditDialog(Context context, GridList gridList, GridList.GridInfo editGrid) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(gridList, "gridList");
        this.gridList = gridList;
        this.editGrid = editGrid;
    }

    private final void prepare() {
        GridList.GridInfo grid = this.editGrid;
        if (grid != null) {
            View viewFindViewById = findViewById(R.id.gridNameText);
            Intrinsics.checkNotNull(viewFindViewById);
            ((TextView) viewFindViewById).setText(grid.getGridName());
            View viewFindViewById2 = findViewById(R.id.gridLoginURIText);
            Intrinsics.checkNotNull(viewFindViewById2);
            ((TextView) viewFindViewById2).setText(grid.getLoginURL());
            View viewFindViewById3 = findViewById(R.id.gridAllowUntrustedCerts);
            Intrinsics.checkNotNull(viewFindViewById3);
            ((CheckBox) viewFindViewById3).setChecked(grid.getAllowUntrustedCertificates());
            View viewFindViewById4 = findViewById(R.id.okButton);
            Intrinsics.checkNotNull(viewFindViewById4);
            ((Button) viewFindViewById4).setText(R.string.save_changes);
            View viewFindViewById5 = findViewById(R.id.deleteButton);
            Intrinsics.checkNotNull(viewFindViewById5);
            viewFindViewById5.setVisibility(0);
            setTitle(R.string.edit_grid_dialog_title);
        } else {
            View viewFindViewById6 = findViewById(R.id.gridNameText);
            Intrinsics.checkNotNull(viewFindViewById6);
            ((TextView) viewFindViewById6).setText("");
            View viewFindViewById7 = findViewById(R.id.gridLoginURIText);
            Intrinsics.checkNotNull(viewFindViewById7);
            ((TextView) viewFindViewById7).setText("");
            View viewFindViewById8 = findViewById(R.id.gridAllowUntrustedCerts);
            Intrinsics.checkNotNull(viewFindViewById8);
            ((CheckBox) viewFindViewById8).setChecked(false);
            View viewFindViewById9 = findViewById(R.id.okButton);
            Intrinsics.checkNotNull(viewFindViewById9);
            ((Button) viewFindViewById9).setText(R.string.add_new_grid);
            View viewFindViewById10 = findViewById(R.id.deleteButton);
            Intrinsics.checkNotNull(viewFindViewById10);
            viewFindViewById10.setVisibility(8);
            setTitle(R.string.new_grid_dialog_title);
        }
        View viewFindViewById11 = findViewById(R.id.gridNameText);
        Intrinsics.checkNotNull(viewFindViewById11);
        viewFindViewById11.requestFocus();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        boolean z = false;
        switch (view.getId()) {
            case R.id.cancelButton /* com.lumiyaviewer.lumiya.R.id.cancelButton */:
                dismiss();
                if (this.onGridEditResultListener != null) {
                    OnGridEditResultListener onGridEditResultListener = this.onGridEditResultListener;
                    Intrinsics.checkNotNull(onGridEditResultListener);
                    onGridEditResultListener.onGridEditCancelled();
                }
                break;
            case R.id.deleteButton /* com.lumiyaviewer.lumiya.R.id.deleteButton */:
                dismiss();
                GridList.GridInfo grid = this.editGrid;
                if (this.onGridEditResultListener != null && grid != null) {
                    OnGridEditResultListener onGridEditResultListener2 = this.onGridEditResultListener;
                    Intrinsics.checkNotNull(onGridEditResultListener2);
                    onGridEditResultListener2.onGridDeleted(grid);
                    break;
                }
                break;
            case R.id.okButton /* com.lumiyaviewer.lumiya.R.id.okButton */:
                View viewFindViewById = findViewById(R.id.gridNameText);
                Intrinsics.checkNotNull(viewFindViewById);
                String gridName = ((TextView) viewFindViewById).getText().toString();
                View viewFindViewById2 = findViewById(R.id.gridLoginURIText);
                Intrinsics.checkNotNull(viewFindViewById2);
                String loginURI = ((TextView) viewFindViewById2).getText().toString();
                View viewFindViewById3 = findViewById(R.id.gridAllowUntrustedCerts);
                Intrinsics.checkNotNull(viewFindViewById3);
                boolean allowUntrustedCerts = ((CheckBox) viewFindViewById3).isChecked();
                if (!Intrinsics.areEqual(gridName, "")) {
                    if (!Intrinsics.areEqual(loginURI, "")) {
                        GridList.GridInfo gridByName = this.gridList.getGridByName(gridName);
                        if (gridByName != null && !Intrinsics.areEqual(gridByName, this.editGrid)) {
                            Toast.makeText(getContext(), getContext().getString(R.string.grid_exists_error), 0).show();
                        } else {
                            dismiss();
                            if (this.onGridEditResultListener != null) {
                                GridList.GridInfo gridInfo = this.editGrid;
                                if (gridInfo == null) {
                                    gridInfo = new GridList.GridInfo(gridName, loginURI, false, UUID.randomUUID());
                                    z = true;
                                } else {
                                    gridInfo.setGridName(gridName);
                                    gridInfo.setLoginURL(loginURI);
                                }
                                gridInfo.setAllowUntrustedCertificates(allowUntrustedCerts);
                                OnGridEditResultListener onGridEditResultListener3 = this.onGridEditResultListener;
                                Intrinsics.checkNotNull(onGridEditResultListener3);
                                onGridEditResultListener3.onGridAdded(gridInfo, z);
                            }
                        }
                    } else {
                        Toast.makeText(getContext(), getContext().getString(R.string.grid_uri_empty_error), 0).show();
                    }
                } else {
                    Toast.makeText(getContext(), getContext().getString(R.string.grid_name_empty_error), 0).show();
                }
                break;
        }
    }

    @Override // androidx.appcompat.app.AppCompatDialog, androidx.activity.ComponentDialog, android.app.Dialog
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.new_grid_dialog_title);
        setContentView(R.layout.grid_edit_dialog);
        View viewFindViewById = findViewById(R.id.okButton);
        Intrinsics.checkNotNull(viewFindViewById);
        viewFindViewById.setOnClickListener(this);
        View viewFindViewById2 = findViewById(R.id.deleteButton);
        Intrinsics.checkNotNull(viewFindViewById2);
        viewFindViewById2.setOnClickListener(this);
        View viewFindViewById3 = findViewById(R.id.cancelButton);
        Intrinsics.checkNotNull(viewFindViewById3);
        viewFindViewById3.setOnClickListener(this);
        prepare();
    }

    public void setOnGridEditResultListener(OnGridEditResultListener onGridEditResultListener) {
        Intrinsics.checkNotNullParameter(onGridEditResultListener, "onGridEditResultListener");
        this.onGridEditResultListener = onGridEditResultListener;
    }
}
