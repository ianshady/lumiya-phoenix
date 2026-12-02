package com.lumiyaviewer.lumiya.ui.chat;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleDataPool;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.avatar.SLMoveEvents;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.CurrentLocationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationInfo;
import com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatFragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ChatNewActivity.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002B\u0005¢\u0006\u0002\u0010\u0003J\b\u0010\n\u001a\u00020\u000bH\u0014J\u001e\u0010\f\u001a\u0004\u0018\u00010\r2\b\u0010\u000e\u001a\u0004\u0018\u00010\r2\b\u0010\u000f\u001a\u0004\u0018\u00010\rH\u0014J\u0012\u0010\u0010\u001a\u00020\u00112\b\u0010\u000e\u001a\u0004\u0018\u00010\rH\u0014J\u001a\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00152\b\u0010\u000e\u001a\u0004\u0018\u00010\rH\u0014J\u001a\u0010\u0016\u001a\u0004\u0018\u00010\u00152\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0014\u001a\u00020\u0015H\u0016J\b\u0010\u0019\u001a\u00020\u0011H\u0014J\b\u0010\u001a\u001a\u00020\u0011H\u0014J\b\u0010\u001b\u001a\u00020\u0011H\u0014J\b\u0010\u001c\u001a\u00020\u0011H\u0014R\u001c\u0010\u0004\u001a\u0010\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00070\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/ChatNewActivity;", "Lcom/lumiyaviewer/lumiya/ui/common/MasterDetailsActivity;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationManager$NotifyCapture;", "()V", "currentLocationInfoSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/CurrentLocationInfo;", "onCurrentLocation", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "getDetailsFragmentFactory", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentActivityFactory;", "getNewDetailsFragmentArguments", "Landroid/os/Bundle;", "bundle", "bundle2", "onCreate", "", "onCreateMasterFragment", "Landroidx/fragment/app/Fragment;", "intent", "Landroid/content/Intent;", "onGetNotifyCaptureIntent", "unreadNotificationInfo", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UnreadNotificationInfo;", "onPause", "onResume", "onStart", "onStop", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ChatNewActivity extends MasterDetailsActivity implements UnreadNotificationManager.NotifyCapture {
    private Subscription<SubscriptionSingleKey, CurrentLocationInfo> currentLocationInfoSubscription;
    private final Subscription.OnData<CurrentLocationInfo> onCurrentLocation = new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.ChatNewActivity$$ExternalSyntheticLambda0
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            ChatNewActivity.onCurrentLocation$lambda$0(ChatNewActivity.this, (CurrentLocationInfo) obj);
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCurrentLocation$lambda$0(ChatNewActivity this$0, CurrentLocationInfo currentLocationInfo) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(currentLocationInfo, "currentLocationInfo");
        ParcelData parcelData = currentLocationInfo.getParcelDataValue();
        String name = parcelData != null ? parcelData.getName() : null;
        if (name == null) {
            name = this$0.getString(R.string.name_loading_title);
        }
        this$0.setDefaultTitle(name, null);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    /* JADX INFO: renamed from: getDetailsFragmentFactory */
    protected FragmentActivityFactory getInventoryDetailsFragmentFactory() {
        return ChatFragmentActivityFactory.INSTANCE.getInstance();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected Bundle getNewDetailsFragmentArguments(Bundle bundle, Bundle bundle2) {
        if (bundle2 != null) {
            return super.getNewDetailsFragmentArguments(bundle, bundle2);
        }
        UUID activeAgentID = ActivityUtils.getActiveAgentID(getIntent());
        if (activeAgentID != null) {
            return ChatFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getLocalChatterID(activeAgentID));
        }
        return super.getNewDetailsFragmentArguments(bundle, null);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity, com.lumiyaviewer.lumiya.ui.common.DetailsActivity, com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setDefaultTitle(getString(R.string.app_name), null);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity
    protected Fragment onCreateMasterFragment(Intent intent, Bundle bundle) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        return ContactsFragment.INSTANCE.newInstance(ActivityUtils.makeFragmentArguments(ActivityUtils.getActiveAgentID(intent), null));
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.manager.UnreadNotificationManager.NotifyCapture
    public Intent onGetNotifyCaptureIntent(UnreadNotificationInfo unreadNotificationInfo, Intent intent) {
        Intrinsics.checkNotNullParameter(unreadNotificationInfo, "unreadNotificationInfo");
        Intrinsics.checkNotNullParameter(intent, "intent");
        intent.addFlags(SLMoveEvents.AGENT_CONTROL_LBUTTON_UP);
        intent.putExtra(MasterDetailsActivity.FROM_SAME_ACTIVITY, true);
        return intent;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        UserManager userManager = ActivityUtils.getUserManager(getIntent());
        if (userManager != null) {
            userManager.getNotificationManager().clearNotifyCapture(this);
        }
        super.onPause();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ConnectedActivity, com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        UserManager userManager = ActivityUtils.getUserManager(getIntent());
        if (userManager != null) {
            userManager.getNotificationManager().setNotifyCapture(this);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        UserManager userManager = ActivityUtils.getUserManager(getIntent());
        if (userManager != null) {
            this.currentLocationInfoSubscription = userManager.getCurrentLocationInfo().subscribe(SubscriptionSingleDataPool.INSTANCE.getSingleDataKey(), UIThreadExecutor.INSTANCE.getInstance(), this.onCurrentLocation);
        }
        Intent intent = getIntent();
        if (intent.hasExtra(ParcelPropertiesFragment.PARCEL_DATA_KEY)) {
            ParcelData parcelData = (ParcelData) intent.getSerializableExtra(ParcelPropertiesFragment.PARCEL_DATA_KEY);
            intent.removeExtra(ParcelPropertiesFragment.PARCEL_DATA_KEY);
            if (userManager != null) {
                DetailsActivity.INSTANCE.showEmbeddedDetails(this, ParcelPropertiesFragment.class, ParcelPropertiesFragment.INSTANCE.makeSelection(userManager.getUserID(), parcelData));
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ThemedActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        if (this.currentLocationInfoSubscription != null) {
            Subscription<SubscriptionSingleKey, CurrentLocationInfo> subscription = this.currentLocationInfoSubscription;
            if (subscription != null) {
                subscription.unsubscribe();
            }
            this.currentLocationInfoSubscription = null;
        }
        super.onStop();
    }
}
