package com.lumiyaviewer.lumiya.ui.common;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.FrameLayout;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TextFieldDialogBuilder.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0002\u0014\u0015B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\f\u001a\u00020\u00002\u0006\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\r\u001a\u00020\u00002\u0006\u0010\u000e\u001a\u00020\u0006H\u0016J\u0010\u0010\u000f\u001a\u00020\u00002\u0006\u0010\u0010\u001a\u00020\nH\u0016J\u0010\u0010\u0011\u001a\u00020\u00002\u0006\u0010\u000b\u001a\u00020\bH\u0016J\b\u0010\u0012\u001a\u00020\u0013H\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/TextFieldDialogBuilder;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "cancelledListener", "Lcom/lumiyaviewer/lumiya/ui/common/TextFieldDialogBuilder$OnTextCancelledListener;", "defaultText", "", "listener", "Lcom/lumiyaviewer/lumiya/ui/common/TextFieldDialogBuilder$OnTextEnteredListener;", "title", "setDefaultText", "setOnTextCancelledListener", "onTextCancelledListener", "setOnTextEnteredListener", "onTextEnteredListener", "setTitle", "show", "", "OnTextCancelledListener", "OnTextEnteredListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TextFieldDialogBuilder {
    private OnTextCancelledListener cancelledListener;
    private final Context context;
    private String defaultText;
    private OnTextEnteredListener listener;
    private String title;

    /* JADX INFO: compiled from: TextFieldDialogBuilder.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/TextFieldDialogBuilder$OnTextCancelledListener;", "", "onTextCancelled", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnTextCancelledListener {
        void onTextCancelled();
    }

    /* JADX INFO: compiled from: TextFieldDialogBuilder.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/TextFieldDialogBuilder$OnTextEnteredListener;", "", "onTextEntered", "", "str", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnTextEnteredListener {
        void onTextEntered(String str);
    }

    public TextFieldDialogBuilder(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.defaultText = "";
    }

    public TextFieldDialogBuilder setDefaultText(String defaultText) {
        Intrinsics.checkNotNullParameter(defaultText, "defaultText");
        this.defaultText = defaultText;
        return this;
    }

    public TextFieldDialogBuilder setOnTextCancelledListener(OnTextCancelledListener onTextCancelledListener) {
        Intrinsics.checkNotNullParameter(onTextCancelledListener, "onTextCancelledListener");
        this.cancelledListener = onTextCancelledListener;
        return this;
    }

    public TextFieldDialogBuilder setOnTextEnteredListener(OnTextEnteredListener onTextEnteredListener) {
        Intrinsics.checkNotNullParameter(onTextEnteredListener, "onTextEnteredListener");
        this.listener = onTextEnteredListener;
        return this;
    }

    public TextFieldDialogBuilder setTitle(String title) {
        Intrinsics.checkNotNullParameter(title, "title");
        this.title = title;
        return this;
    }

    public void show() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this.context);
        builder.setTitle(this.title);
        final EditText editText = new EditText(this.context);
        editText.setText(this.defaultText);
        editText.setSingleLine(true);
        FrameLayout frameLayout = new FrameLayout(this.context);
        int applyDimension = (int) TypedValue.applyDimension(1, 10.0f, this.context.getResources().getDisplayMetrics());
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, -2);
        layoutParams.leftMargin = applyDimension;
        layoutParams.rightMargin = applyDimension;
        editText.setLayoutParams(layoutParams);
        frameLayout.addView(editText);
        builder.setView(frameLayout);
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                TextFieldDialogBuilder.show$lambda$0(TextFieldDialogBuilder.this, dialogInterface, i);
            }
        });
        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                TextFieldDialogBuilder.show$lambda$1(TextFieldDialogBuilder.this, editText, dialogInterface, i);
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void show$lambda$0(TextFieldDialogBuilder this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.dismiss();
        OnTextCancelledListener onTextCancelledListener = this$0.cancelledListener;
        if (onTextCancelledListener != null) {
            onTextCancelledListener.onTextCancelled();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void show$lambda$1(TextFieldDialogBuilder this$0, EditText editText, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(editText, "$editText");
        dialogInterface.dismiss();
        OnTextEnteredListener onTextEnteredListener = this$0.listener;
        if (onTextEnteredListener != null) {
            onTextEnteredListener.onTextEntered(editText.getText().toString());
        }
    }
}
