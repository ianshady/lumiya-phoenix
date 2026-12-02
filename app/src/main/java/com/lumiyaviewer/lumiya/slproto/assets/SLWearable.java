package com.lumiyaviewer.lumiya.slproto.assets;

import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetData;
import com.lumiyaviewer.lumiya.slproto.users.manager.assets.AssetKey;
import java.util.UUID;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SLWearable.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\b\n\u0002\u0010\u0003\n\u0002\b\u0005\b\u0016\u0018\u0000 12\b\u0012\u0004\u0012\u00020\u00020\u00012\u00020\u0003:\u000212B7\b\u0016\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\t\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\u000e¢\u0006\u0002\u0010\u000fJ\u0006\u0010$\u001a\u00020%J\u0006\u0010&\u001a\u00020\u001dJ\u0006\u0010'\u001a\u00020\u001dJ\u0006\u0010(\u001a\u00020\u001bJ\u0006\u0010)\u001a\u00020#J\u0010\u0010*\u001a\u00020%2\u0006\u0010+\u001a\u00020\u0002H\u0016J\u0010\u0010,\u001a\u00020%2\u0006\u0010-\u001a\u00020.H\u0016J\b\u0010/\u001a\u00020%H\u0002J\u000e\u00100\u001a\u00020%2\u0006\u0010\u001a\u001a\u00020\u001bR\u001c\u0010\n\u001a\u0004\u0018\u00010\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0016\u001a\u000e\u0012\u0004\u0012\u00020\u0015\u0012\u0004\u0012\u00020\u00020\u0017X\u0082.¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u001e\u001a\u0004\u0018\u00010\tX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001f\u0010\u0011\"\u0004\b \u0010\u0013R\u0010\u0010!\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\"\u001a\u0004\u0018\u00010#X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00063"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetData;", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnError;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "executor", "Ljava/util/concurrent/Executor;", "uuid", "Ljava/util/UUID;", "assetID", "wearableType", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "onWearableStatusChangeListener", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable$OnWearableStatusChangeListener;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;Ljava/util/concurrent/Executor;Ljava/util/UUID;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable$OnWearableStatusChangeListener;)V", "getAssetID", "()Ljava/util/UUID;", "setAssetID", "(Ljava/util/UUID;)V", "assetKey", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/assets/AssetKey;", "assetSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "fetchRetries", "", "inventoryName", "", "isFailed", "", "itemID", "getItemID", "setItemID", "statusChangeListener", "wearableData", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableData;", "dispose", "", "getIsFailed", "getIsValid", "getName", "getWearableData", "onData", "assetData", "onError", "th", "", "retryFetch", "setInventoryName", "Companion", "OnWearableStatusChangeListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SLWearable implements Subscription.OnData<AssetData>, Subscription.OnError {
    private static final Companion Companion = new Companion(null);

    @Deprecated
    public static final int MAX_FETCH_RETRIES = 3;
    private UUID assetID;
    private AssetKey assetKey;
    private Subscription<AssetKey, AssetData> assetSubscription;
    private int fetchRetries;
    private String inventoryName;
    private boolean isFailed;
    private UUID itemID;
    private OnWearableStatusChangeListener statusChangeListener;
    private UserManager userManager;
    private SLWearableData wearableData;

    /* JADX INFO: compiled from: SLWearable.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable$OnWearableStatusChangeListener;", "", "onWearableStatusChanged", "", "wearable", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnWearableStatusChangeListener {
        void onWearableStatusChanged(SLWearable wearable);
    }

    public final UUID getAssetID() {
        return this.assetID;
    }

    public final void setAssetID(UUID uuid) {
        this.assetID = uuid;
    }

    public final UUID getItemID() {
        return this.itemID;
    }

    public final void setItemID(UUID uuid) {
        this.itemID = uuid;
    }

    /* JADX INFO: compiled from: SLWearable.kt */
    @Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0082\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable$Companion;", "", "()V", "MAX_FETCH_RETRIES", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }

    public SLWearable(UserManager userManager, Executor executor, UUID uuid, UUID assetID, SLWearableType wearableType, OnWearableStatusChangeListener onWearableStatusChangeListener) {
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        Intrinsics.checkNotNullParameter(executor, "executor");
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(assetID, "assetID");
        Intrinsics.checkNotNullParameter(wearableType, "wearableType");
        Intrinsics.checkNotNullParameter(onWearableStatusChangeListener, "onWearableStatusChangeListener");
        this.inventoryName = "";
        this.itemID = uuid;
        this.assetID = assetID;
        this.statusChangeListener = onWearableStatusChangeListener;
        this.userManager = userManager;
        AssetKey key = AssetKey.INSTANCE.createAssetKey(null, null, assetID, wearableType.getAssetType().getTypeCode());
        this.assetKey = key;
        Debug.Printf("Wearable: subscribing for wearable %s", assetID);
        this.assetSubscription = userManager.getAssetResponseCacher().getPool().subscribe(key, executor, this, this);
    }

    private final void retryFetch() {
        UserManager manager;
        if (this.fetchRetries >= 3) {
            return;
        }
        this.fetchRetries++;
        AssetKey key = this.assetKey;
        if (key == null || (manager = this.userManager) == null) {
            return;
        }
        try {
            manager.getAssetResponseCacher().requestUpdate(key);
        } catch (Exception e) {
            Debug.Printf("Wearable: retry request failed for asset %s", this.assetID);
        }
    }

    public final void dispose() {
        Debug.Printf("Wearable: unsubscribing for wearable %s", this.assetID);
        Subscription<AssetKey, AssetData> subscription = this.assetSubscription;
        if (subscription == null) {
            Intrinsics.throwUninitializedPropertyAccessException("assetSubscription");
            subscription = null;
        }
        subscription.unsubscribe();
    }

    public final boolean getIsFailed() {
        return this.isFailed;
    }

    public final boolean getIsValid() {
        return this.wearableData != null;
    }

    public final String getName() {
        if (this.inventoryName != null) {
            return this.inventoryName;
        }
        SLWearableData wearableData = this.wearableData;
        if (wearableData != null) {
            return wearableData.name;
        }
        return this.isFailed ? "(Failed to load)" : "(loading)";
    }

    public final SLWearableData getWearableData() {
        SLWearableData sLWearableData = this.wearableData;
        Intrinsics.checkNotNull(sLWearableData);
        return sLWearableData;
    }

    @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
    public void onData(AssetData assetData) {
        Intrinsics.checkNotNullParameter(assetData, "assetData");
        byte[] assetBytes = assetData.getData();
        if (assetData.getStatus() != 1 || assetBytes == null) {
            Debug.Printf("Wearable: asset transfer failed for asset %s", this.assetID);
            this.isFailed = true;
            retryFetch();
        } else {
            try {
                this.wearableData = new SLWearableData(assetBytes);
                Debug.Printf("Wearable: retrieved wearable data for asset %s", this.assetID);
                this.isFailed = false;
            } catch (SLWearableData.WearableFormatException e) {
                Debug.Printf("Wearable: failed to parse wearable data for asset %s", this.assetID);
                this.isFailed = true;
                retryFetch();
            }
        }
        OnWearableStatusChangeListener onWearableStatusChangeListener = this.statusChangeListener;
        if (onWearableStatusChangeListener != null) {
            onWearableStatusChangeListener.onWearableStatusChanged(this);
        }
    }

    @Override // com.lumiyaviewer.lumiya.react.Subscription.OnError
    public void onError(Throwable th) {
        Intrinsics.checkNotNullParameter(th, "th");
        Debug.Printf("Wearable: got error for asset %s", this.assetID);
        this.isFailed = true;
        retryFetch();
        OnWearableStatusChangeListener onWearableStatusChangeListener = this.statusChangeListener;
        if (onWearableStatusChangeListener != null) {
            onWearableStatusChangeListener.onWearableStatusChanged(this);
        }
    }

    public final void setInventoryName(String inventoryName) {
        Intrinsics.checkNotNullParameter(inventoryName, "inventoryName");
        this.inventoryName = inventoryName;
    }
}
