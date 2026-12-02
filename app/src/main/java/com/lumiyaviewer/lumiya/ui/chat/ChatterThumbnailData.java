package com.lumiyaviewer.lumiya.ui.chat;

import android.graphics.Bitmap;
import android.view.View;
import com.google.common.base.Objects;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.res.ResourceConsumer;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserPicBitmapCache;
import com.lumiyaviewer.lumiya.ui.common.ChatterFragment;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.lang.ref.WeakReference;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatterThumbnailData.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005¢\u0006\u0002\u0010\u0006J\u001a\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\u0006\u0010\u0016\u001a\u00020\u0011J\b\u0010\u0017\u001a\u0004\u0018\u00010\tJ\u000e\u0010\u0018\u001a\u00020\u00112\u0006\u0010\u0019\u001a\u00020\u001aJ\u0010\u0010\u001b\u001a\u00020\u00112\b\u0010\u001c\u001a\u0004\u0018\u00010\u001dR\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0018\u0010\n\u001a\f\u0012\u0002\b\u0003\u0012\u0002\b\u0003\u0018\u00010\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\n\u0012\u0004\u0012\u00020\u0005\u0018\u00010\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatterThumbnailData;", "Lcom/lumiyaviewer/lumiya/res/ResourceConsumer;", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "view", "Landroid/view/View;", "(Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;Landroid/view/View;)V", "bitmapData", "Ljava/util/concurrent/atomic/AtomicReference;", "Landroid/graphics/Bitmap;", "subscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "updateView", "Ljava/lang/ref/WeakReference;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "OnResourceReady", "", "obj", "", "z", "", "dispose", "getBitmapData", "onCurrentLocationInfo", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "requestBitmap", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ChatterThumbnailData implements ResourceConsumer {
    private final AtomicReference<Bitmap> bitmapData;
    private final Subscription<?, ?> subscription;
    private final WeakReference<View> updateView;
    private final UserManager userManager;

    public ChatterThumbnailData(ChatterID chatterID, View view) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        this.bitmapData = new AtomicReference<>();
        this.updateView = view != null ? new WeakReference<>(view) : null;
        this.userManager = chatterID.getUserManager();
        UserManager userManager = this.userManager;
        if (userManager == null) {
            this.subscription = null;
            return;
        }
        if (chatterID.getChatterType() == ChatterID.ChatterType.Local) {
            this.subscription = userManager.getCurrentLocationInfo().subscribe(SubscriptionSingleDataPool.INSTANCE.getSingleDataKey(), UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatterThumbnailData$$ExternalSyntheticLambda0
                @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
                public final void onData(Object obj) {
                    ChatterThumbnailData._init_$lambda$0(ChatterThumbnailData.this, (CurrentLocationInfo) obj);
                }
            });
        } else if (chatterID.isValidUUID()) {
            this.subscription = chatterID.getPictureID(userManager, UIThreadExecutor.INSTANCE.getInstance(), new ChatterID.OnChatterPictureIDListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatterThumbnailData$$ExternalSyntheticLambda1
                @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterID.OnChatterPictureIDListener
                public final void onChatterPictureID(UUID uuid) {
                    ChatterThumbnailData._init_$lambda$1(ChatterThumbnailData.this, uuid);
                }
            });
        } else {
            this.subscription = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$0(ChatterThumbnailData this$0, CurrentLocationInfo obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onCurrentLocationInfo(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void _init_$lambda$1(ChatterThumbnailData this$0, UUID uuid) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.requestBitmap(uuid);
    }

    public final void onCurrentLocationInfo(CurrentLocationInfo currentLocationInfo) {
        View view;
        Intrinsics.checkNotNullParameter(currentLocationInfo, "currentLocationInfo");
        ParcelData parcelData = currentLocationInfo.getParcelDataValue();
        UUID snapshotUUID = parcelData != null ? parcelData.getSnapshotUUID() : null;
        UserManager userManager = this.userManager;
        if (snapshotUUID == null || Objects.equal(snapshotUUID, UUIDPool.ZeroUUID) || userManager == null) {
            this.bitmapData.set(null);
            WeakReference<View> weakReference = this.updateView;
            if (weakReference == null || (view = weakReference.get()) == null) {
                return;
            }
            view.postInvalidate();
            return;
        }
        userManager.getUserPicBitmapCache().RequestResource(snapshotUUID, this);
    }

    public final void requestBitmap(UUID uuid) {
        UserManager userManager = this.userManager;
        if (uuid == null || Objects.equal(uuid, UUIDPool.ZeroUUID) || userManager == null) {
            return;
        }
        userManager.getUserPicBitmapCache().RequestResource(uuid, this);
    }

    @Override // com.lumiyaviewer.lumiya.res.ResourceConsumer
    public void OnResourceReady(Object obj, boolean z) {
        View view;
        if (obj instanceof Bitmap) {
            this.bitmapData.set((Bitmap) obj);
            WeakReference<View> weakReference = this.updateView;
            if (weakReference == null || (view = weakReference.get()) == null) {
                return;
            }
            view.postInvalidate();
        }
    }

    public final void dispose() {
        UserPicBitmapCache userPicBitmapCache;
        Subscription<?, ?> subscription = this.subscription;
        if (subscription != null) {
            subscription.unsubscribe();
        }
        UserManager userManager = this.userManager;
        if (userManager != null && (userPicBitmapCache = userManager.getUserPicBitmapCache()) != null) {
            userPicBitmapCache.CancelRequest(this);
        }
        this.bitmapData.set(null);
    }

    public final Bitmap getBitmapData() {
        return this.bitmapData.get();
    }
}
