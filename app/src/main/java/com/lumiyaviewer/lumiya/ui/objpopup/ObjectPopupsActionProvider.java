package com.lumiyaviewer.lumiya.ui.objpopup;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.core.view.ActionProvider;
import com.lumiyaviewer.lumiya.phoenix.R;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectPopupsActionProvider.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u00012\u00020\u0002:\u0001\u0016B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\b\u0010\f\u001a\u00020\rH\u0016J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\b\u0010\u0012\u001a\u00020\u0011H\u0016J\b\u0010\u0013\u001a\u00020\rH\u0016J\u000e\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0006\u001a\u00020\u0007J\u0010\u0010\u0015\u001a\u00020\u000f2\b\u0010\b\u001a\u0004\u0018\u00010\tR\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0017"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsActionProvider;", "Landroidx/core/view/ActionProvider;", "Landroid/view/View$OnClickListener;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "objectPopupCount", "", "objectPopupsClickListener", "Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsActionProvider$ObjectPopupsClickListener;", "popupCountTextView", "Landroid/widget/TextView;", "isVisible", "", "onClick", "", "view", "Landroid/view/View;", "onCreateActionView", "overridesItemVisibility", "setObjectPopupCount", "setObjectPopupsClickListener", "ObjectPopupsClickListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ObjectPopupsActionProvider extends ActionProvider implements View.OnClickListener {
    private int objectPopupCount;
    private ObjectPopupsClickListener objectPopupsClickListener;
    private TextView popupCountTextView;

    /* JADX INFO: compiled from: ObjectPopupsActionProvider.kt */
    @Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsActionProvider$ObjectPopupsClickListener;", "", "onObjectPopupsClicked", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface ObjectPopupsClickListener {
        void onObjectPopupsClicked();
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public ObjectPopupsActionProvider(Context context) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    @Override // androidx.core.view.ActionProvider
    public boolean isVisible() {
        return this.objectPopupCount != 0;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        ObjectPopupsClickListener objectPopupsClickListener = this.objectPopupsClickListener;
        if (objectPopupsClickListener != null) {
            objectPopupsClickListener.onObjectPopupsClicked();
        }
    }

    @Override // androidx.core.view.ActionProvider
    public View onCreateActionView() {
        View inflate = LayoutInflater.from(getContext()).inflate(R.layout.object_popups_action_provider, (ViewGroup) null);
        TextView textView = (TextView) inflate.findViewById(R.id.popupCountTextView);
        this.popupCountTextView = textView;
        if (textView != null) {
            textView.setText(String.valueOf(this.objectPopupCount));
        }
        inflate.setOnClickListener(this);
        Intrinsics.checkNotNull(inflate);
        return inflate;
    }

    @Override // androidx.core.view.ActionProvider
    public boolean overridesItemVisibility() {
        return true;
    }

    public final void setObjectPopupCount(int objectPopupCount) {
        if (this.objectPopupCount != objectPopupCount) {
            this.objectPopupCount = objectPopupCount;
            TextView textView = this.popupCountTextView;
            if (textView != null) {
                textView.setText(String.valueOf(objectPopupCount));
            }
            refreshVisibility();
        }
    }

    public final void setObjectPopupsClickListener(ObjectPopupsClickListener objectPopupsClickListener) {
        this.objectPopupsClickListener = objectPopupsClickListener;
    }
}
