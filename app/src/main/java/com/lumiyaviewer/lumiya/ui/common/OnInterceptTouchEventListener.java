package com.lumiyaviewer.lumiya.ui.common;

import android.view.MotionEvent;
import androidx.core.app.NotificationCompat;
import kotlin.Metadata;

/* JADX INFO: compiled from: OnInterceptTouchEventListener.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0007\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/OnInterceptTouchEventListener;", "", "dispatchTouchEvent", "", NotificationCompat.CATEGORY_EVENT, "Landroid/view/MotionEvent;", "onInterceptTouchEvent", "onTouchEvent", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface OnInterceptTouchEventListener {
    boolean dispatchTouchEvent(MotionEvent event);

    boolean onInterceptTouchEvent(MotionEvent event);

    boolean onTouchEvent(MotionEvent event);
}
