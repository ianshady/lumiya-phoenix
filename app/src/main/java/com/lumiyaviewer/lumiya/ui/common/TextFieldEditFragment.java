package com.lumiyaviewer.lumiya.ui.common;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TextFieldEditFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000h\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\b&\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\b\u0010\n\u001a\u00020\u000bH\u0002J\u0010\u0010\f\u001a\u00020\u00072\u0006\u0010\r\u001a\u00020\u000eH$J\b\u0010\u000f\u001a\u00020\u0005H\u0016J\u0012\u0010\u0010\u001a\u00020\u000b2\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0016J\u0018\u0010\u0013\u001a\u00020\u000b2\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0016J&\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001a\u001a\u00020\u001b2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001d2\b\u0010\u0011\u001a\u0004\u0018\u00010\u0012H\u0016J\u0010\u0010\u001e\u001a\u00020\u00052\u0006\u0010\u001f\u001a\u00020\tH\u0016J \u0010 \u001a\u00020\u000b2\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020\u0007H$J\u0010\u0010&\u001a\u00020\u000b2\u0006\u0010\u0006\u001a\u00020\u0007H\u0004R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/TextFieldEditFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/BackButtonHandler;", "()V", "hasChanged", "", "originalText", "", "undoMenuItem", "Landroid/view/MenuItem;", "closeFragment", "", "getFieldHint", "context", "Landroid/content/Context;", "onBackButtonPressed", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onOptionsItemSelected", "menuItem", "saveEditedText", "agentCircuit", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "str", "setOriginalText", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class TextFieldEditFragment extends ChatterFragment implements BackButtonHandler {
    private boolean hasChanged;
    private String originalText = "";
    private Button saveButton;
    private MenuItem undoMenuItem;

    protected abstract String getFieldHint(Context context);

    protected abstract boolean saveEditedText(SLAgentCircuit agentCircuit, ChatterID chatterID, String str);

    private final void closeFragment() {
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).closeDetailsFragment(this);
        }
    }

    /** Build 9.55: explicit Save at the bottom of every
     * profile text edit page (About / First Life / Notes /
     * Pick description all share this fragment). Previously
     * saving only happened via the back-button dialog, so
     * there was no visible save ability. Persists through
     * the same saveEditedText protocol path, then closes. */
    public boolean performSave() {
        View view = getView();
        if (view == null) {
            return false;
        }
        String text = ((TextView) view.findViewById(
                R.id.field_edit_text)).getText().toString();
        UserManager userManager = getUserManager();
        ChatterID chatterID = getChatterID();
        SLAgentCircuit circuit = userManager != null
                ? userManager.getActiveAgentCircuit() : null;
        if (circuit == null || chatterID == null) {
            if (getContext() != null) {
                Toast.makeText(getContext(),
                        "Could not save: not connected",
                        Toast.LENGTH_SHORT).show();
            }
            return false;
        }
        if (!saveEditedText(circuit, chatterID, text)) {
            if (getContext() != null) {
                Toast.makeText(getContext(),
                        "Could not save: profile not loaded yet, try again",
                        Toast.LENGTH_SHORT).show();
            }
            return false;
        }
        this.originalText = text;
        this.hasChanged = false;
        updateSaveButton();
        if (getContext() != null) {
            Toast.makeText(getContext(), "Saved",
                    Toast.LENGTH_SHORT).show();
        }
        closeFragment();
        return true;
    }

    private void updateSaveButton() {
        if (this.saveButton != null) {
            this.saveButton.setEnabled(this.hasChanged);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.BackButtonHandler
    public boolean onBackButtonPressed() {
        View view = getView();
        if (view == null) {
            return false;
        }
        final String charSequence = ((TextView) view.findViewById(R.id.field_edit_text)).getText().toString();
        if (Objects.equal(charSequence, this.originalText)) {
            return false;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage(getString(R.string.save_changes_question)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                TextFieldEditFragment.onBackButtonPressed$lambda$0(TextFieldEditFragment.this, charSequence, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                TextFieldEditFragment.onBackButtonPressed$lambda$1(TextFieldEditFragment.this, dialogInterface, i);
            }
        });
        builder.create().show();
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onBackButtonPressed$lambda$0(TextFieldEditFragment this$0, String charSequence, DialogInterface dialogInterface, int i) {
        SLAgentCircuit activeAgentCircuit;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(charSequence, "$charSequence");
        dialogInterface.dismiss();
        UserManager userManager = this$0.getUserManager();
        ChatterID chatterID = this$0.getChatterID();
        if (userManager != null && chatterID != null && (activeAgentCircuit = userManager.getActiveAgentCircuit()) != null
                && !this$0.saveEditedText(activeAgentCircuit, chatterID, charSequence)) {
            return;
        }
        this$0.closeFragment();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onBackButtonPressed$lambda$1(TextFieldEditFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.cancel();
        this$0.closeFragment();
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
        menuInflater.inflate(R.menu.user_notes_edit_menu, menu);
        this.undoMenuItem = menu.findItem(R.id.item_undo);
        MenuItem menuItem = this.undoMenuItem;
        if (menuItem == null) {
            return;
        }
        menuItem.setVisible(this.hasChanged);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View inflate = layoutInflater.inflate(R.layout.user_text_field_edit, viewGroup, false);
        final TextView textView = (TextView) inflate.findViewById(R.id.field_edit_text);
        Context context = layoutInflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        textView.setHint(getFieldHint(context));
        textView.addTextChangedListener(new TextWatcher() { // from class: com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment.onCreateView.1
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                boolean z = !Objects.equal(textView.getText().toString(), TextFieldEditFragment.this.originalText);
                if (z != TextFieldEditFragment.this.hasChanged) {
                    TextFieldEditFragment.this.hasChanged = z;
                    MenuItem menuItem = TextFieldEditFragment.this.undoMenuItem;
                    if (menuItem != null) {
                        menuItem.setVisible(TextFieldEditFragment.this.hasChanged);
                    }
                    TextFieldEditFragment.this.updateSaveButton();
                }
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }
        });
        if (inflate instanceof LinearLayout) {
            Button save = new Button(layoutInflater.getContext());
            save.setText("Save");
            save.setContentDescription("Save profile changes");
            save.setEnabled(this.hasChanged);
            save.setOnClickListener(v -> performSave());
            LinearLayout.LayoutParams saveLp =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
            int margin = Math.round(8 * layoutInflater.getContext()
                    .getResources().getDisplayMetrics().density);
            saveLp.setMargins(margin, margin, margin, margin);
            save.setLayoutParams(saveLp);
            ((LinearLayout) inflate).addView(save);
            this.saveButton = save;
        }
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        if (menuItem.getItemId() == R.id.item_undo) {
            final View view = getView();
            if (view == null || Objects.equal(((TextView) view.findViewById(R.id.field_edit_text)).getText().toString(), this.originalText)) {
                return true;
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setMessage(getString(R.string.discard_changes_question)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment$$ExternalSyntheticLambda2
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    TextFieldEditFragment.onOptionsItemSelected$lambda$2(view, TextFieldEditFragment.this, dialogInterface, i);
                }
            }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TextFieldEditFragment$$ExternalSyntheticLambda3
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            });
            builder.create().show();
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onOptionsItemSelected$lambda$2(View $view, TextFieldEditFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        ((TextView) $view.findViewById(R.id.field_edit_text)).setText(this$0.originalText);
        dialogInterface.dismiss();
    }

    protected final void setOriginalText(String originalText) {
        Intrinsics.checkNotNullParameter(originalText, "originalText");
        // Build 9.55: a refresh re-delivery must not wipe
        // text the user has already typed.
        if (this.hasChanged) {
            return;
        }
        this.originalText = originalText;
        this.hasChanged = false;
        updateSaveButton();
        View view = getView();
        if (view != null) {
            ((TextView) view.findViewById(R.id.field_edit_text)).setText(originalText);
        }
    }
}
