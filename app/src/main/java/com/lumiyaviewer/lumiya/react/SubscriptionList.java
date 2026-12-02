package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.TypeIntrinsics;

/* JADX INFO: compiled from: SubscriptionList.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0000\n\u0002\b\u0004\n\u0002\u0010\u0003\n\u0000\n\u0002\u0010#\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0000\n\u0002\u0010\u000b\n\u0002\b\n\b\u0016\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u00020\u0003B\u0005¢\u0006\u0002\u0010\u0004J\u001a\u0010\f\u001a\u00020\r2\u0012\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u000fJ\r\u0010\u0010\u001a\u0004\u0018\u00018\u0001¢\u0006\u0002\u0010\u0011J\b\u0010\u0012\u001a\u0004\u0018\u00010\bJ\"\u0010\u0013\u001a\u0016\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u000f\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u0016J\u0006\u0010\u0017\u001a\u00020\u0016J\u0016\u0010\u0018\u001a\u00020\r2\u000e\u0010\u0019\u001a\n\u0012\u0002\b\u0003\u0012\u0002\b\u00030\u000bJ\u001a\u0010\u001a\u001a\u00020\r2\u0012\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u000fJ\u0015\u0010\u001b\u001a\u00020\r2\b\u0010\u001c\u001a\u0004\u0018\u00018\u0001¢\u0006\u0002\u0010\u001dJ\u0010\u0010\u001e\u001a\u00020\r2\b\u0010\u001f\u001a\u0004\u0018\u00010\bR\u0012\u0010\u0005\u001a\u0004\u0018\u00018\u0001X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u0006R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R \u0010\t\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u000b0\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionList;", "K", ExifInterface.GPS_DIRECTION_TRUE, "", "()V", "lastData", "Ljava/lang/Object;", "lastError", "", "subscriptions", "", "Lcom/lumiyaviewer/lumiya/react/Subscription$SubscriptionReference;", "addSubscription", "", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "getData", "()Ljava/lang/Object;", "getError", "getSubscriptions", "", "removeCollected", "", "isEmpty", "removeByReference", "subscriptionReference", "removeSubscription", "setData", "data", "(Ljava/lang/Object;)V", "setError", "error", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SubscriptionList<K, T> {
    private T lastData;
    private Throwable lastError;
    private final Set<Subscription.SubscriptionReference<K, T>> subscriptions = new HashSet();

    public final void addSubscription(Subscription<K, T> subscription) {
        Intrinsics.checkNotNullParameter(subscription, "subscription");
        this.subscriptions.add(subscription.getReference$app_debug());
    }

    public final T getData() {
        return this.lastData;
    }

    /* JADX INFO: renamed from: getError, reason: from getter */
    public final Throwable getLastError() {
        return this.lastError;
    }

    public final List<Subscription<K, T>> getSubscriptions(boolean removeCollected) {
        List result = null;
        Iterator<Subscription.SubscriptionReference<K, T>> it = this.subscriptions.iterator();
        while (it.hasNext()) {
            Subscription<K, T> subscription = (Subscription) it.next().get();
            if (subscription != null) {
                if (result == null) {
                    List result2 = new ArrayList(this.subscriptions.size());
                    result = result2;
                }
                result.add(subscription);
            } else if (removeCollected) {
                it.remove();
            }
        }
        return result;
    }

    public final boolean isEmpty() {
        return this.subscriptions.isEmpty();
    }

    public final void removeByReference(Subscription.SubscriptionReference<?, ?> subscriptionReference) {
        Intrinsics.checkNotNullParameter(subscriptionReference, "subscriptionReference");
        TypeIntrinsics.asMutableCollection(this.subscriptions).remove(subscriptionReference);
    }

    public final void removeSubscription(Subscription<K, T> subscription) {
        Intrinsics.checkNotNullParameter(subscription, "subscription");
        this.subscriptions.remove(subscription.getReference$app_debug());
    }

    public final void setData(T data) {
        this.lastData = data;
        this.lastError = null;
    }

    public final void setError(Throwable error) {
        this.lastData = null;
        this.lastError = error;
    }
}
