package com.lumiyaviewer.lumiya.react;

import androidx.exifinterface.media.ExifInterface;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SubscriptionSingleDataPool.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u0000 \r*\u0004\b\u0000\u0010\u00012\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u0002H\u00010\u0002:\u0001\rB\u0005¢\u0006\u0002\u0010\u0004J\r\u0010\u0007\u001a\u0004\u0018\u00018\u0000¢\u0006\u0002\u0010\bJ\u001c\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00028\u00000\u00062\u0006\u0010\n\u001a\u00020\u0003H\u0014J\u0006\u0010\u000b\u001a\u00020\u0003J\u001c\u0010\f\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00028\u00000\u00062\u0006\u0010\n\u001a\u00020\u0003H\u0014R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00028\u00000\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleDataPool;", ExifInterface.GPS_DIRECTION_TRUE, "Lcom/lumiyaviewer/lumiya/react/SubscriptionGenericDataPool;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "()V", "entry", "Lcom/lumiyaviewer/lumiya/react/SubscriptionList;", "getData", "()Ljava/lang/Object;", "getExistingSubscriptions", "key", "getKey", "getSubscriptions", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SubscriptionSingleDataPool<T> extends SubscriptionGenericDataPool<SubscriptionSingleKey, T> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final SubscriptionList<SubscriptionSingleKey, T> entry = new SubscriptionList<>();

    @JvmStatic
    public static final SubscriptionSingleKey getSingleDataKey() {
        return INSTANCE.getSingleDataKey();
    }

    /* JADX INFO: compiled from: SubscriptionSingleDataPool.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleDataPool$Companion;", "", "()V", "getSingleDataKey", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SubscriptionSingleKey getSingleDataKey() {
            return SubscriptionSingleKey.Value;
        }
    }

    public final T getData() {
        return this.entry.getData();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.react.SubscriptionGenericDataPool
    public SubscriptionList<SubscriptionSingleKey, T> getExistingSubscriptions(SubscriptionSingleKey key) {
        Intrinsics.checkNotNullParameter(key, "key");
        return this.entry;
    }

    public final SubscriptionSingleKey getKey() {
        return SubscriptionSingleKey.Value;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.lumiyaviewer.lumiya.react.SubscriptionGenericDataPool
    public SubscriptionList<SubscriptionSingleKey, T> getSubscriptions(SubscriptionSingleKey key) {
        Intrinsics.checkNotNullParameter(key, "key");
        return this.entry;
    }
}
