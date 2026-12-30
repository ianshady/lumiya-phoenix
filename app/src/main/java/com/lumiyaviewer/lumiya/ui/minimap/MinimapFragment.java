package com.lumiyaviewer.lumiya.ui.minimap;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.SLMinimap;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MinimapFragment.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 '2\u00020\u00012\u00020\u0002:\u0001'B\u0005¢\u0006\u0002\u0010\u0003J&\u0010\u0012\u001a\u0004\u0018\u00010\u00132\u0006\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0016J\u0010\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\tH\u0002J\u0010\u0010\u001d\u001a\u00020\u001b2\u0006\u0010\u001e\u001a\u00020\u000bH\u0002J\b\u0010\u001f\u001a\u00020\u001bH\u0016J\b\u0010 \u001a\u00020\u001bH\u0016J\u0012\u0010!\u001a\u00020\u001b2\b\u0010\"\u001a\u0004\u0018\u00010#H\u0016J\u0010\u0010$\u001a\u00020\u001b2\u0006\u0010%\u001a\u00020\u0011H\u0002J\b\u0010&\u001a\u00020\u001bH\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u000b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00110\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/MinimapFragment;", "Landroidx/fragment/app/Fragment;", "Lcom/lumiyaviewer/lumiya/ui/minimap/MinimapView$OnUserClickListener;", "()V", "isMapLoaded", "", "mapLoadingProgressSubscription", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MapLoadingProgress;", "minimapBitmapSubscription", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$MinimapBitmap;", "timeoutHandler", "Landroid/os/Handler;", "timeoutRunnable", "Ljava/lang/Runnable;", "userLocationsSubscription", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLMinimap$UserLocations;", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onMapLoadingProgress", "", "progress", "onMinimapBitmap", "minimapBitmap", "onStart", "onStop", "onUserClick", "uuid", "Ljava/util/UUID;", "onUserLocations", "userLocations", "retryLoading", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MinimapFragment extends Fragment implements MinimapView.OnUserClickListener {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final long MAP_LOAD_TIMEOUT_MS = 10000;
    private boolean isMapLoaded;
    private final Handler timeoutHandler = new Handler(Looper.getMainLooper());
    private final Runnable timeoutRunnable = new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.minimap.MinimapFragment$$ExternalSyntheticLambda0
        @Override // java.lang.Runnable
        public final void run() {
            MinimapFragment.timeoutRunnable$lambda$0(MinimapFragment.this);
        }
    };
    private final SubscriptionData<SubscriptionSingleKey, SLMinimap.MinimapBitmap> minimapBitmapSubscription = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.minimap.MinimapFragment$$ExternalSyntheticLambda1
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            MinimapFragment.minimapBitmapSubscription$lambda$1(MinimapFragment.this, (SLMinimap.MinimapBitmap) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, SLMinimap.UserLocations> userLocationsSubscription = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.minimap.MinimapFragment$$ExternalSyntheticLambda2
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            MinimapFragment.userLocationsSubscription$lambda$2(MinimapFragment.this, (SLMinimap.UserLocations) obj);
        }
    }, null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, SLMinimap.MapLoadingProgress> mapLoadingProgressSubscription = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.minimap.MinimapFragment$$ExternalSyntheticLambda3
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            MinimapFragment.mapLoadingProgressSubscription$lambda$3(MinimapFragment.this, (SLMinimap.MapLoadingProgress) obj);
        }
    }, null, 4, null);

    @JvmStatic
    public static final Fragment newInstance(UUID uuid) {
        return INSTANCE.newInstance(uuid);
    }

    /* JADX INFO: compiled from: MinimapFragment.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/MinimapFragment$Companion;", "", "()V", "MAP_LOAD_TIMEOUT_MS", "", "newInstance", "Landroidx/fragment/app/Fragment;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Fragment newInstance(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            MinimapFragment minimapFragment = new MinimapFragment();
            minimapFragment.setArguments(ActivityUtils.makeFragmentArguments(uuid, null));
            return minimapFragment;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void timeoutRunnable$lambda$0(MinimapFragment this$0) {
        View view;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (!this$0.isMapLoaded && (view = this$0.getView()) != null) {
            SkeletonTileGridView skeletonGrid = (SkeletonTileGridView) view.findViewById(R.id.skeletonTileGridView);
            EmptyStateView emptyState = (EmptyStateView) view.findViewById(R.id.emptyStateView);
            if (skeletonGrid != null) {
                skeletonGrid.setVisibility(8);
            }
            if (emptyState == null) {
                return;
            }
            emptyState.setVisibility(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void minimapBitmapSubscription$lambda$1(MinimapFragment this$0, SLMinimap.MinimapBitmap obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onMinimapBitmap(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void userLocationsSubscription$lambda$2(MinimapFragment this$0, SLMinimap.UserLocations obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onUserLocations(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void mapLoadingProgressSubscription$lambda$3(MinimapFragment this$0, SLMinimap.MapLoadingProgress obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onMapLoadingProgress(obj);
    }

    private final void onMinimapBitmap(SLMinimap.MinimapBitmap minimapBitmap) {
        MinimapView minimapView;
        View view = getView();
        if (view == null || (minimapView = (MinimapView) view.findViewById(R.id.minimapView)) == null) {
            return;
        }
        minimapView.setMinimapBitmap(minimapBitmap);
    }

    private final void onUserLocations(SLMinimap.UserLocations userLocations) {
        MinimapView minimapView;
        View view = getView();
        if (view == null || (minimapView = (MinimapView) view.findViewById(R.id.minimapView)) == null) {
            return;
        }
        minimapView.setUserLocations(userLocations);
    }

    private final void onMapLoadingProgress(SLMinimap.MapLoadingProgress progress) {
        View view = getView();
        if (view == null) {
            return;
        }
        SkeletonTileGridView skeletonGrid = (SkeletonTileGridView) view.findViewById(R.id.skeletonTileGridView);
        EmptyStateView emptyState = (EmptyStateView) view.findViewById(R.id.emptyStateView);
        if (skeletonGrid != null) {
            skeletonGrid.updateProgress(progress);
        }
        if (progress.isComplete()) {
            this.isMapLoaded = true;
            this.timeoutHandler.removeCallbacks(this.timeoutRunnable);
            if (emptyState == null) {
                return;
            }
            emptyState.setVisibility(8);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        /* BUILD 9.201: @showminimap=n /
         * @showworldmap=n blank the map. */
        try {
            UserManager um9201 = ActivityUtils
                    .getUserManager(getArguments());
            if (um9201 != null
                    && um9201.getActiveAgentCircuit()
                            != null
                    && !um9201.getActiveAgentCircuit()
                            .getModules()
                            .getRlvController()
                            .canShowMinimap9201()) {
                return new View(inflater.getContext());
            }
        } catch (Exception ignored) {
        }
        View view = inflater.inflate(R.layout.minimap_fragment, container, false);
        MinimapView minimapView = (MinimapView) view.findViewById(R.id.minimapView);
        if (minimapView != null) {
            minimapView.setOnUserClickListener(this);
        }
        EmptyStateView emptyStateView = (EmptyStateView) view.findViewById(R.id.emptyStateView);
        if (emptyStateView != null) {
            emptyStateView.setOnRetryClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.minimap.MinimapFragment$$ExternalSyntheticLambda4
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    MinimapFragment.onCreateView$lambda$4(MinimapFragment.this, view2);
                }
            });
        }
        return view;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$4(MinimapFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.retryLoading();
    }

    private final void retryLoading() {
        View view = getView();
        if (view == null) {
            return;
        }
        SkeletonTileGridView skeletonGrid = (SkeletonTileGridView) view.findViewById(R.id.skeletonTileGridView);
        EmptyStateView emptyState = (EmptyStateView) view.findViewById(R.id.emptyStateView);
        if (emptyState != null) {
            emptyState.setVisibility(8);
        }
        if (skeletonGrid != null) {
            skeletonGrid.resetGrid();
        }
        if (skeletonGrid != null) {
            skeletonGrid.setVisibility(0);
        }
        this.isMapLoaded = false;
        this.timeoutHandler.removeCallbacks(this.timeoutRunnable);
        this.timeoutHandler.postDelayed(this.timeoutRunnable, MAP_LOAD_TIMEOUT_MS);
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager != null) {
            this.mapLoadingProgressSubscription.subscribe(userManager.getMapLoadingProgressPool(), SubscriptionSingleKey.Value);
            this.minimapBitmapSubscription.subscribe(userManager.getMinimapBitmapPool(), SubscriptionSingleKey.Value);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        this.isMapLoaded = false;
        View view = getView();
        if (view != null) {
            SkeletonTileGridView skeletonGrid = (SkeletonTileGridView) view.findViewById(R.id.skeletonTileGridView);
            EmptyStateView emptyState = (EmptyStateView) view.findViewById(R.id.emptyStateView);
            if (emptyState != null) {
                emptyState.setVisibility(8);
            }
            if (skeletonGrid != null) {
                skeletonGrid.resetGrid();
            }
            if (skeletonGrid != null) {
                skeletonGrid.setVisibility(0);
            }
        }
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager != null) {
            this.minimapBitmapSubscription.subscribe(userManager.getMinimapBitmapPool(), SubscriptionSingleKey.Value);
            this.userLocationsSubscription.subscribe(userManager.getUserLocationsPool(), SubscriptionSingleKey.Value);
            this.mapLoadingProgressSubscription.subscribe(userManager.getMapLoadingProgressPool(), SubscriptionSingleKey.Value);
        } else {
            this.minimapBitmapSubscription.unsubscribe();
            this.userLocationsSubscription.unsubscribe();
            this.mapLoadingProgressSubscription.unsubscribe();
        }
        this.timeoutHandler.removeCallbacks(this.timeoutRunnable);
        this.timeoutHandler.postDelayed(this.timeoutRunnable, MAP_LOAD_TIMEOUT_MS);
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        this.timeoutHandler.removeCallbacks(this.timeoutRunnable);
        this.minimapBitmapSubscription.unsubscribe();
        this.userLocationsSubscription.unsubscribe();
        this.mapLoadingProgressSubscription.unsubscribe();
        super.onStop();
    }

    @Override // com.lumiyaviewer.lumiya.ui.minimap.MinimapView.OnUserClickListener
    public void onUserClick(UUID uuid) {
        MinimapView minimapView;
        FragmentManager fragmentManager = getParentFragmentManager();
        Intrinsics.checkNotNullExpressionValue(fragmentManager, "getParentFragmentManager(...)");
        Fragment detailsFragment = fragmentManager.findFragmentById(R.id.details);
        if (detailsFragment instanceof NearbyPeopleMinimapFragment) {
            ((NearbyPeopleMinimapFragment) detailsFragment).setSelectedUser(uuid);
        }
        View view = getView();
        if (view == null || (minimapView = (MinimapView) view.findViewById(R.id.minimapView)) == null) {
            return;
        }
        minimapView.setSelectedUser(uuid);
    }
}
