package com.lumiyaviewer.lumiya.ui.common;

import android.content.Context;
import android.widget.TextView;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterNameDisplayer.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u001c\u0010\r\u001a\u00020\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\n2\b\u0010\u0010\u001a\u0004\u0018\u00010\fH\u0016J\b\u0010\u0011\u001a\u00020\u000eH\u0002J\n\u0010\u0012\u001a\u0004\u0018\u00010\u0006H\u0016J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0016H\u0016J\u0010\u0010\u0017\u001a\u00020\u000e2\u0006\u0010\u0018\u001a\u00020\bH\u0016J\u0012\u0010\u0019\u001a\u00020\u000e2\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0016J\b\u0010\u001a\u001a\u00020\u000eH\u0016J\b\u0010\u001b\u001a\u00020\u000eH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ChatterNameDisplayer;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "()V", "alreadyUpdated", "", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "nameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "nameTextView", "Landroid/widget/TextView;", "picView", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "bindViews", "", "textView", "chatterPicView", "clearViews", "getChatterID", "getResolvedName", "", "context", "Landroid/content/Context;", "onChatterNameUpdated", "chatterNameRetriever", "setChatterID", "unbindViews", "updateViews", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatterNameDisplayer implements ChatterNameRetriever.OnChatterNameUpdated {
    private boolean alreadyUpdated;
    private ChatterID chatterID;
    private ChatterNameRetriever nameRetriever;
    private TextView nameTextView;
    private ChatterPicView picView;

    private final void clearViews() {
        if (this.nameTextView != null) {
            TextView textView = this.nameTextView;
            Intrinsics.checkNotNull(textView);
            textView.setText("");
        }
        if (this.picView != null) {
            ChatterPicView chatterPicView = this.picView;
            Intrinsics.checkNotNull(chatterPicView);
            chatterPicView.setChatterID(null, null);
        }
    }

    private final void updateViews() {
        String string;
        if (this.chatterID == null || this.nameRetriever == null) {
            clearViews();
            return;
        }
        ChatterNameRetriever chatterNameRetriever = this.nameRetriever;
        Intrinsics.checkNotNull(chatterNameRetriever);
        String resolvedName = chatterNameRetriever.getResolvedName();
        if (this.nameTextView != null) {
            TextView textView = this.nameTextView;
            Intrinsics.checkNotNull(textView);
            if (resolvedName != null) {
                string = resolvedName;
            } else {
                TextView textView2 = this.nameTextView;
                Intrinsics.checkNotNull(textView2);
                string = textView2.getContext().getString(R.string.name_loading_title);
            }
            textView.setText(string);
        }
        if (this.picView != null) {
            ChatterPicView chatterPicView = this.picView;
            Intrinsics.checkNotNull(chatterPicView);
            chatterPicView.setChatterID(this.chatterID, resolvedName);
        }
    }

    public void bindViews(TextView textView, ChatterPicView chatterPicView) {
        this.nameTextView = textView;
        this.picView = chatterPicView;
        updateViews();
    }

    public ChatterID getChatterID() {
        return this.chatterID;
    }

    public String getResolvedName(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        ChatterNameRetriever chatterNameRetriever = this.nameRetriever;
        String resolvedName = chatterNameRetriever != null ? chatterNameRetriever.getResolvedName() : null;
        if (resolvedName != null) {
            return resolvedName;
        }
        String string = context.getString(R.string.name_loading_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        return string;
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        if (chatterNameRetriever == this.nameRetriever) {
            this.alreadyUpdated = true;
            updateViews();
        }
    }

    public void setChatterID(ChatterID chatterID) {
        if (Objects.equal(chatterID, this.chatterID)) {
            return;
        }
        if (this.nameRetriever != null) {
            ChatterNameRetriever chatterNameRetriever = this.nameRetriever;
            Intrinsics.checkNotNull(chatterNameRetriever);
            chatterNameRetriever.dispose();
            this.nameRetriever = null;
        }
        this.chatterID = chatterID;
        if (chatterID == null) {
            clearViews();
            return;
        }
        this.alreadyUpdated = false;
        this.nameRetriever = new ChatterNameRetriever(chatterID, this, UIThreadExecutor.INSTANCE.getInstance(), false);
        ChatterNameRetriever chatterNameRetriever2 = this.nameRetriever;
        Intrinsics.checkNotNull(chatterNameRetriever2);
        chatterNameRetriever2.subscribe();
        if (this.alreadyUpdated) {
            return;
        }
        if (this.nameTextView != null) {
            TextView textView = this.nameTextView;
            Intrinsics.checkNotNull(textView);
            textView.setText(R.string.name_loading_title);
        }
        if (this.picView != null) {
            ChatterPicView chatterPicView = this.picView;
            Intrinsics.checkNotNull(chatterPicView);
            chatterPicView.setChatterID(null, null);
        }
    }

    public void unbindViews() {
        this.nameTextView = null;
        this.picView = null;
    }
}
