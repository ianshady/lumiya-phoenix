package com.lumiyaviewer.lumiya.ui.minimap;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import androidx.appcompat.app.ActionBar;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.lumiyaviewer.lumiya.databinding.SplitTwoPanelsBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ConnectedActivity;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MinimapActivity.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0011\u001a\u00020\u00122\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0014J\u0012\u0010\u0015\u001a\u00020\u00122\b\u0010\u0005\u001a\u0004\u0018\u00010\bH\u0002J\b\u0010\u0016\u001a\u00020\u0012H\u0014J\b\u0010\u0017\u001a\u00020\u0012H\u0014J\b\u0010\u0018\u001a\u00020\u0012H\u0014J\u001c\u0010\u0019\u001a\u00020\u00122\b\u0010\u001a\u001a\u0004\u0018\u00010\u001b2\b\u0010\u001c\u001a\u0004\u0018\u00010\u001bH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\b0\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/minimap/MinimapActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/ConnectedActivity;", "()V", "binding", "Lcom/lumiyaviewer/lumiya/databinding/SplitTwoPanelsBinding;", "currentLocationInfo", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "detailsLayout", "Landroid/view/ViewGroup;", "selectorLayout", "Landroid/widget/FrameLayout;", "splitMainLayout", "Landroid/widget/LinearLayout;", "splitObjectPopupsLeftSpacer", "Landroid/view/View;", "onCreate", "", "bundle", "Landroid/os/Bundle;", "onCurrentLocationInfo", "onDestroy", "onStart", "onStop", "setActivityTitle", "str", "", "str2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MinimapActivity extends ConnectedActivity {
    private SplitTwoPanelsBinding binding;
    private final SubscriptionData<SubscriptionSingleKey, CurrentLocationInfo> currentLocationInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.minimap.MinimapActivity$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            MinimapActivity.currentLocationInfo$lambda$0(MinimapActivity.this, (CurrentLocationInfo) obj);
        }
    }, null, 4, null);
    private ViewGroup detailsLayout;
    private FrameLayout selectorLayout;
    private LinearLayout splitMainLayout;
    private View splitObjectPopupsLeftSpacer;

    /* JADX INFO: Access modifiers changed from: private */
    public static final void currentLocationInfo$lambda$0(MinimapActivity this$0, CurrentLocationInfo obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onCurrentLocationInfo(obj);
    }

    private final void onCurrentLocationInfo(CurrentLocationInfo currentLocationInfo) {
        if (currentLocationInfo != null) {
            ParcelData parcelData = currentLocationInfo.getParcelDataValue();
            String name = parcelData != null ? parcelData.getName() : null;
            if (name == null) {
                name = getString(R.string.name_loading_title);
            }
            setActivityTitle(name, getString(R.string.nearby_users_format, new Object[]{Integer.valueOf(currentLocationInfo.getNearbyUsers())}));
        }
    }

    private final void setActivityTitle(String str, String str2) {
        ActionBar supportActionBar = getSupportActionBar();
        if (supportActionBar != null) {
            supportActionBar.setTitle(str);
            supportActionBar.setSubtitle(str2);
        }
        setTitle(str);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        SplitTwoPanelsBinding currentBinding = SplitTwoPanelsBinding.inflate(getLayoutInflater());
        Intrinsics.checkNotNullExpressionValue(currentBinding, "inflate(...)");
        this.binding = currentBinding;
        setContentView(currentBinding.getRoot());
        this.detailsLayout = currentBinding.detailsWithOnlineStatus;
        this.selectorLayout = currentBinding.selector;
        this.splitMainLayout = currentBinding.splitMainLayout;
        this.splitObjectPopupsLeftSpacer = currentBinding.splitObjectPopupsLeftSpacer;
        if (getResources().getConfiguration().orientation == 2) {
            LinearLayout linearLayout = this.splitMainLayout;
            Intrinsics.checkNotNull(linearLayout);
            linearLayout.setOrientation(0);
            FrameLayout frameLayout = this.selectorLayout;
            Intrinsics.checkNotNull(frameLayout);
            ViewGroup.LayoutParams layoutParams = frameLayout.getLayoutParams();
            Intrinsics.checkNotNull(layoutParams, "null cannot be cast to non-null type android.widget.LinearLayout.LayoutParams");
            LinearLayout.LayoutParams layoutParams2 = (LinearLayout.LayoutParams) layoutParams;
            layoutParams2.width = -2;
            layoutParams2.height = -1;
            layoutParams2.weight = 0.0f;
            FrameLayout frameLayout2 = this.selectorLayout;
            Intrinsics.checkNotNull(frameLayout2);
            frameLayout2.setLayoutParams(layoutParams2);
            ViewGroup viewGroup = this.detailsLayout;
            Intrinsics.checkNotNull(viewGroup);
            ViewGroup.LayoutParams layoutParams3 = viewGroup.getLayoutParams();
            Intrinsics.checkNotNull(layoutParams3, "null cannot be cast to non-null type android.widget.LinearLayout.LayoutParams");
            LinearLayout.LayoutParams layoutParams4 = (LinearLayout.LayoutParams) layoutParams3;
            layoutParams4.width = -1;
            layoutParams4.height = -1;
            layoutParams4.weight = 1.0f;
            ViewGroup viewGroup2 = this.detailsLayout;
            Intrinsics.checkNotNull(viewGroup2);
            viewGroup2.setLayoutParams(layoutParams4);
        } else {
            LinearLayout linearLayout2 = this.splitMainLayout;
            Intrinsics.checkNotNull(linearLayout2);
            linearLayout2.setOrientation(1);
            FrameLayout frameLayout3 = this.selectorLayout;
            Intrinsics.checkNotNull(frameLayout3);
            ViewGroup.LayoutParams layoutParams5 = frameLayout3.getLayoutParams();
            Intrinsics.checkNotNull(layoutParams5, "null cannot be cast to non-null type android.widget.LinearLayout.LayoutParams");
            LinearLayout.LayoutParams layoutParams6 = (LinearLayout.LayoutParams) layoutParams5;
            layoutParams6.width = -1;
            layoutParams6.height = -2;
            layoutParams6.weight = 0.0f;
            FrameLayout frameLayout4 = this.selectorLayout;
            Intrinsics.checkNotNull(frameLayout4);
            frameLayout4.setLayoutParams(layoutParams6);
            ViewGroup viewGroup3 = this.detailsLayout;
            Intrinsics.checkNotNull(viewGroup3);
            ViewGroup.LayoutParams layoutParams7 = viewGroup3.getLayoutParams();
            Intrinsics.checkNotNull(layoutParams7, "null cannot be cast to non-null type android.widget.LinearLayout.LayoutParams");
            LinearLayout.LayoutParams layoutParams8 = (LinearLayout.LayoutParams) layoutParams7;
            layoutParams8.width = -1;
            layoutParams8.height = -1;
            layoutParams8.weight = 1.0f;
            ViewGroup viewGroup4 = this.detailsLayout;
            Intrinsics.checkNotNull(viewGroup4);
            viewGroup4.setLayoutParams(layoutParams8);
            View view = this.splitObjectPopupsLeftSpacer;
            Intrinsics.checkNotNull(view);
            view.setVisibility(8);
        }
        UUID activeAgentID = ActivityUtils.getActiveAgentID(getIntent());
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        Intrinsics.checkNotNullExpressionValue(supportFragmentManager, "getSupportFragmentManager(...)");
        if (activeAgentID == null) {
            finish();
            return;
        }
        FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
        Intrinsics.checkNotNullExpressionValue(beginTransaction, "beginTransaction(...)");
        if (supportFragmentManager.findFragmentById(R.id.selector) == null) {
            beginTransaction.add(R.id.selector, MinimapFragment.INSTANCE.newInstance(activeAgentID));
        }
        if (supportFragmentManager.findFragmentById(R.id.details) == null) {
            beginTransaction.add(R.id.details, NearbyPeopleMinimapFragment.INSTANCE.newInstance(activeAgentID));
        }
        beginTransaction.commit();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        UserManager userManager = ActivityUtils.getUserManager(getIntent());
        if (userManager != null) {
            this.currentLocationInfo.subscribe(userManager.getCurrentLocationInfo(), SubscriptionSingleKey.Value);
        } else {
            this.currentLocationInfo.unsubscribe();
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        this.currentLocationInfo.unsubscribe();
        super.onStop();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        this.binding = null;
        this.detailsLayout = null;
        this.selectorLayout = null;
        this.splitMainLayout = null;
        this.splitObjectPopupsLeftSpacer = null;
        super.onDestroy();
    }
}
