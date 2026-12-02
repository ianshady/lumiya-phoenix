package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import java.util.HashMap;
import java.util.Map;
import kotlin.Metadata;

/* JADX INFO: compiled from: SubscriptionDataPool.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000b\n\u0000\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0003B\u0005¢\u0006\u0002\u0010\u0004J#\u0010\b\u001a\u0010\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u0001\u0018\u00010\u00072\u0006\u0010\t\u001a\u00028\u0000H\u0014¢\u0006\u0002\u0010\nJ!\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00072\u0006\u0010\t\u001a\u00028\u0000H\u0014¢\u0006\u0002\u0010\nJ\u001c\u0010\f\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00002\u0006\u0010\r\u001a\u00020\u000eH\u0016R&\u0010\u0005\u001a\u001a\u0012\u0004\u0012\u00028\u0000\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionDataPool;", "K", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/SubscriptionGenericDataPool;", "()V", "entries", "", "Lcom/lumiyaviewer/lumiya/react/SubscriptionList;", "getExistingSubscriptions", "key", "(Ljava/lang/Object;)Lcom/lumiyaviewer/lumiya/react/SubscriptionList;", "getSubscriptions", "setCanContainNulls", "canContainNulls", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SubscriptionDataPool<K, T> extends SubscriptionGenericDataPool<K, T> {
    private final Map<K, SubscriptionList<K, T>> entries = new HashMap();

    @Override // com.lumiyaviewer.lumiya.react.SubscriptionGenericDataPool
    protected SubscriptionList<K, T> getExistingSubscriptions(K key) {
        return this.entries.get(key);
    }

    @Override // com.lumiyaviewer.lumiya.react.SubscriptionGenericDataPool
    protected SubscriptionList<K, T> getSubscriptions(K key) {
        SubscriptionList<K, T> subscriptionList;
        Map<K, SubscriptionList<K, T>> map = this.entries;
        SubscriptionList<K, T> subscriptionList2 = map.get(key);
        if (subscriptionList2 == null) {
            subscriptionList = new SubscriptionList<>();
            map.put(key, subscriptionList);
        } else {
            subscriptionList = subscriptionList2;
        }
        return subscriptionList;
    }

    @Override // com.lumiyaviewer.lumiya.react.SubscriptionGenericDataPool
    public SubscriptionDataPool<K, T> setCanContainNulls(boolean canContainNulls) {
        super.setCanContainNulls(canContainNulls);
        return this;
    }
}
