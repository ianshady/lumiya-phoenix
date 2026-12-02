package com.lumiyaviewer.lumiya.ui.common;

import android.text.Spannable;
import android.text.method.LinkMovementMethod;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LinkMovementMethodSafe.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001:\u0001\u0015B\u0005¢\u0006\u0002\u0010\u0002J(\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016J(\u0010\u000f\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016J \u0010\u0010\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\u0011H\u0016J \u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\r\u001a\u00020\u0011H\u0016J\u0010\u0010\u0013\u001a\u00020\u00142\b\u0010\u0003\u001a\u0004\u0018\u00010\u0004R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/LinkMovementMethodSafe;", "Landroid/text/method/LinkMovementMethod;", "()V", "onLinkOpenErrorListener", "Lcom/lumiyaviewer/lumiya/ui/common/LinkMovementMethodSafe$OnLinkOpenErrorListener;", "onKeyDown", "", "widget", "Landroid/widget/TextView;", "buffer", "Landroid/text/Spannable;", "keyCode", "", NotificationCompat.CATEGORY_EVENT, "Landroid/view/KeyEvent;", "onKeyUp", "onTouchEvent", "Landroid/view/MotionEvent;", "onTrackballEvent", "setOnLinkOpenErrorListener", "", "OnLinkOpenErrorListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LinkMovementMethodSafe extends LinkMovementMethod {
    private OnLinkOpenErrorListener onLinkOpenErrorListener;

    /* JADX INFO: compiled from: LinkMovementMethodSafe.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/LinkMovementMethodSafe$OnLinkOpenErrorListener;", "", "OnLinkOpenError", "", "message", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnLinkOpenErrorListener {
        void OnLinkOpenError(String message);
    }

    @Override // android.text.method.BaseMovementMethod, android.text.method.MovementMethod
    public boolean onKeyDown(TextView widget, Spannable buffer, int keyCode, KeyEvent event) {
        Intrinsics.checkNotNullParameter(widget, "widget");
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        Intrinsics.checkNotNullParameter(event, "event");
        try {
            return super.onKeyDown(widget, buffer, keyCode, event);
        } catch (Exception e) {
            OnLinkOpenErrorListener onLinkOpenErrorListener = this.onLinkOpenErrorListener;
            if (onLinkOpenErrorListener != null) {
                onLinkOpenErrorListener.OnLinkOpenError("Failed to open selected URL.");
            }
            return false;
        }
    }

    @Override // android.text.method.BaseMovementMethod, android.text.method.MovementMethod
    public boolean onKeyUp(TextView widget, Spannable buffer, int keyCode, KeyEvent event) {
        Intrinsics.checkNotNullParameter(widget, "widget");
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        Intrinsics.checkNotNullParameter(event, "event");
        try {
            return super.onKeyUp(widget, buffer, keyCode, event);
        } catch (Exception e) {
            OnLinkOpenErrorListener onLinkOpenErrorListener = this.onLinkOpenErrorListener;
            if (onLinkOpenErrorListener != null) {
                onLinkOpenErrorListener.OnLinkOpenError("Failed to open selected URL.");
            }
            return false;
        }
    }

    @Override // android.text.method.LinkMovementMethod, android.text.method.ScrollingMovementMethod, android.text.method.BaseMovementMethod, android.text.method.MovementMethod
    public boolean onTouchEvent(TextView widget, Spannable buffer, MotionEvent event) {
        Intrinsics.checkNotNullParameter(widget, "widget");
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        Intrinsics.checkNotNullParameter(event, "event");
        try {
            return super.onTouchEvent(widget, buffer, event);
        } catch (Exception e) {
            OnLinkOpenErrorListener onLinkOpenErrorListener = this.onLinkOpenErrorListener;
            if (onLinkOpenErrorListener != null) {
                onLinkOpenErrorListener.OnLinkOpenError("Failed to open selected URL.");
            }
            return false;
        }
    }

    @Override // android.text.method.BaseMovementMethod, android.text.method.MovementMethod
    public boolean onTrackballEvent(TextView widget, Spannable buffer, MotionEvent event) {
        Intrinsics.checkNotNullParameter(widget, "widget");
        Intrinsics.checkNotNullParameter(buffer, "buffer");
        Intrinsics.checkNotNullParameter(event, "event");
        try {
            return super.onTrackballEvent(widget, buffer, event);
        } catch (Exception e) {
            OnLinkOpenErrorListener onLinkOpenErrorListener = this.onLinkOpenErrorListener;
            if (onLinkOpenErrorListener != null) {
                onLinkOpenErrorListener.OnLinkOpenError("Failed to open selected URL.");
            }
            return false;
        }
    }

    public final void setOnLinkOpenErrorListener(OnLinkOpenErrorListener onLinkOpenErrorListener) {
        this.onLinkOpenErrorListener = onLinkOpenErrorListener;
    }
}
