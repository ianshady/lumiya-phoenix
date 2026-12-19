package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.StreamingMediaService;
import com.lumiyaviewer.lumiya.databinding.ParcelPropertiesFragmentBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscribable;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ParcelData;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterNameDisplayer;
import com.lumiyaviewer.lumiya.ui.common.ChatterReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.ImageAssetView;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ParcelPropertiesFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u0084\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\t\b\u0016\u0018\u0000 ;2\u00020\u0001:\u0001;B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u001c\u001a\u00020\u001dH\u0002J\u0012\u0010\u001e\u001a\u00020\u001d2\b\u0010\u001f\u001a\u0004\u0018\u00010\u0006H\u0002J&\u0010 \u001a\u0004\u0018\u00010!2\u0006\u0010\"\u001a\u00020#2\b\u0010$\u001a\u0004\u0018\u00010%2\b\u0010&\u001a\u0004\u0018\u00010'H\u0016J\b\u0010(\u001a\u00020\u001dH\u0016J\b\u0010)\u001a\u00020\u001dH\u0016J\u0017\u0010*\u001a\u00020\u001d2\b\u0010+\u001a\u0004\u0018\u00010\rH\u0002¢\u0006\u0002\u0010,J\b\u0010-\u001a\u00020\u001dH\u0016J\b\u0010.\u001a\u00020\u001dH\u0016J\b\u0010/\u001a\u00020\u001dH\u0016J\b\u00100\u001a\u00020\u001dH\u0016J\u0010\u00101\u001a\u00020\u001d2\u0006\u00102\u001a\u000203H\u0002J\b\u00104\u001a\u00020\u001dH\u0016J\u0018\u00105\u001a\u00020\u001d2\u0006\u0010\u001f\u001a\u00020\u00062\u0006\u00102\u001a\u000203H\u0002J\b\u00106\u001a\u00020\u001dH\u0016J\b\u00107\u001a\u00020\u001dH\u0016J\b\u00108\u001a\u00020\u001dH\u0002J\b\u00109\u001a\u00020\u001dH\u0002J\b\u0010:\u001a\u00020\u001dH\u0002R\u001a\u0010\u0003\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u000b\u001a\u000e\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\r0\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0014\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u001bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006<"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/ParcelPropertiesFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "()V", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "binding", "Lcom/lumiyaviewer/lumiya/databinding/ParcelPropertiesFragmentBinding;", "homeLocationExecutor", "Ljava/util/concurrent/ExecutorService;", "isPlayingMedia", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "", "mainHandler", "Landroid/os/Handler;", "ownerNameDisplayer", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterNameDisplayer;", ParcelPropertiesFragment.PARCEL_DATA_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "setHomeFuture", "Ljava/util/concurrent/Future;", "setHomeGeneration", "Ljava/util/concurrent/atomic/AtomicInteger;", "setHomeProgressDialog", "Landroid/app/ProgressDialog;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "cancelSetHomeLocation", "", "onAgentCircuit", "sLAgentCircuit", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onDestroy", "onDestroyView", "onIsPlayingMedia", "bool", "(Ljava/lang/Boolean;)V", "onOwnerProfileButton", "onParcelMediaPlay", "onParcelMediaStop", "onSetHomeButton", "onSetHomeConfirmed", "dialogInterface", "Landroid/content/DialogInterface;", "onSimRestartButton", "onSimRestartConfirmed", "onStart", "onStop", "startSetHomeLocation", "updatePlayingStatus", "updateSimOptions", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ParcelPropertiesFragment extends FragmentWithTitle {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String PARCEL_DATA_KEY = "parcelData";
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit;
    private ParcelPropertiesFragmentBinding binding;
    private final ExecutorService homeLocationExecutor;
    private final SubscriptionData<SubscriptionSingleKey, Boolean> isPlayingMedia;
    private final Handler mainHandler;
    private final ChatterNameDisplayer ownerNameDisplayer = new ChatterNameDisplayer();
    private ParcelData parcelData;
    private Future<?> setHomeFuture;
    private final AtomicInteger setHomeGeneration;
    private ProgressDialog setHomeProgressDialog;
    private UserManager userManager;

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, ParcelData parcelData) {
        return INSTANCE.makeSelection(uuid, parcelData);
    }

    public ParcelPropertiesFragment() {
        ExecutorService executorServiceNewSingleThreadExecutor = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda2
            @Override // java.util.concurrent.ThreadFactory
            public final Thread newThread(Runnable runnable) {
                return ParcelPropertiesFragment.homeLocationExecutor$lambda$0(runnable);
            }
        });
        Intrinsics.checkNotNullExpressionValue(executorServiceNewSingleThreadExecutor, "newSingleThreadExecutor(...)");
        this.homeLocationExecutor = executorServiceNewSingleThreadExecutor;
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.setHomeGeneration = new AtomicInteger(0);
        this.isPlayingMedia = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda3
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ParcelPropertiesFragment.isPlayingMedia$lambda$1(ParcelPropertiesFragment.this, ((Boolean) obj).booleanValue());
            }
        }, null, 4, null);
        this.agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda4
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                ParcelPropertiesFragment.agentCircuit$lambda$2(ParcelPropertiesFragment.this, (SLAgentCircuit) obj);
            }
        }, null, 4, null);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Thread homeLocationExecutor$lambda$0(Runnable runnable) {
        Thread thread = new Thread(runnable, "SetHomeLocation");
        thread.setDaemon(true);
        return thread;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void isPlayingMedia$lambda$1(ParcelPropertiesFragment this$0, boolean bool) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onIsPlayingMedia(Boolean.valueOf(bool));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$2(ParcelPropertiesFragment this$0, SLAgentCircuit circuit) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(circuit, "circuit");
        this$0.onAgentCircuit(circuit);
    }

    private final void onAgentCircuit(SLAgentCircuit sLAgentCircuit) {
        updateSimOptions();
    }

    private final void onIsPlayingMedia(Boolean bool) {
        updatePlayingStatus();
    }

    private final void updatePlayingStatus() {
        ParcelPropertiesFragmentBinding b = this.binding;
        if (b == null) {
            return;
        }
        Boolean data = this.isPlayingMedia.getData();
        boolean booleanValue = data != null && data.booleanValue();
        b.parcelMediaPlayButton.setVisibility(booleanValue ? 8 : 0);
        b.parcelMediaStopButton.setVisibility(booleanValue ? 0 : 8);
    }

    private final void updateSimOptions() {
        ParcelPropertiesFragmentBinding b = this.binding;
        if (b == null) {
            return;
        }
        SLAgentCircuit data = this.agentCircuit.getData();
        b.simRestartCardView.setVisibility((data == null || !data.getIsEstateManager()) ? 8 : 0);
    }

    private final void onSimRestartConfirmed(SLAgentCircuit sLAgentCircuit, DialogInterface dialogInterface) {
        sLAgentCircuit.RestartRegion(120);
        Toast.makeText(requireContext(), R.string.region_restart_ok_message, 1).show();
        dialogInterface.dismiss();
    }

    private final void onSetHomeConfirmed(DialogInterface dialogInterface) {
        dialogInterface.dismiss();
        startSetHomeLocation();
    }

    private final void startSetHomeLocation() {
        final int generation = this.setHomeGeneration.incrementAndGet();
        ProgressDialog progressDialog = this.setHomeProgressDialog;
        if (progressDialog != null) {
            progressDialog.dismiss();
        }
        this.setHomeProgressDialog = ProgressDialog.show(requireContext(), null, getString(R.string.setting_home_location), true);
        this.setHomeFuture = this.homeLocationExecutor.submit(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                ParcelPropertiesFragment.startSetHomeLocation$lambda$4(ParcelPropertiesFragment.this, generation);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startSetHomeLocation$lambda$4(final ParcelPropertiesFragment this$0, final int $generation) {
        SLModules modules;
        SLUserProfiles userProfiles;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        SLAgentCircuit circuit = this$0.agentCircuit.getData();
        final boolean success = (circuit == null || (modules = circuit.getModules()) == null || (userProfiles = modules.getUserProfiles()) == null) ? false : userProfiles.SetHomeLocation();
        this$0.mainHandler.post(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                ParcelPropertiesFragment.startSetHomeLocation$lambda$4$lambda$3($generation, this$0, success);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void startSetHomeLocation$lambda$4$lambda$3(int $generation, ParcelPropertiesFragment this$0, boolean $success) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if ($generation != this$0.setHomeGeneration.get()) {
            return;
        }
        ProgressDialog progressDialog = this$0.setHomeProgressDialog;
        if (progressDialog != null) {
            progressDialog.dismiss();
        }
        this$0.setHomeProgressDialog = null;
        Context ctx = this$0.getContext();
        if (ctx == null) {
            return;
        }
        new AlertDialog.Builder(ctx).setMessage($success ? R.string.set_home_success : R.string.set_home_failed).setCancelable(true).create().show();
    }

    private final void cancelSetHomeLocation() {
        this.setHomeGeneration.incrementAndGet();
        Future<?> future = this.setHomeFuture;
        if (future != null) {
            future.cancel(true);
        }
        this.setHomeFuture = null;
        ProgressDialog progressDialog = this.setHomeProgressDialog;
        if (progressDialog != null) {
            progressDialog.dismiss();
        }
        this.setHomeProgressDialog = null;
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        ParcelPropertiesFragmentBinding b = ParcelPropertiesFragmentBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(b, "inflate(...)");
        this.binding = b;
        this.ownerNameDisplayer.bindViews(b.parcelOwnerName, b.parcelOwnerPic);
        b.parcelImageView.setVerticalFit(true);
        b.parcelImageView.setAlignTop(true);
        b.parcelOwnerProfileButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ParcelPropertiesFragment.onCreateView$lambda$5(ParcelPropertiesFragment.this, view);
            }
        });
        b.parcelMediaPlayButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ParcelPropertiesFragment.onCreateView$lambda$6(ParcelPropertiesFragment.this, view);
            }
        });
        b.parcelMediaStopButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ParcelPropertiesFragment.onCreateView$lambda$7(ParcelPropertiesFragment.this, view);
            }
        });
        b.parcelSetHomeButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda7
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ParcelPropertiesFragment.onCreateView$lambda$8(ParcelPropertiesFragment.this, view);
            }
        });
        b.simRestartButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda8
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                ParcelPropertiesFragment.onCreateView$lambda$9(ParcelPropertiesFragment.this, view);
            }
        });
        return b.getRoot();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$5(ParcelPropertiesFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onOwnerProfileButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$6(ParcelPropertiesFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onParcelMediaPlay();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$7(ParcelPropertiesFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onParcelMediaStop();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$8(ParcelPropertiesFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onSetHomeButton();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$9(ParcelPropertiesFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onSimRestartButton();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        cancelSetHomeLocation();
        if (this.binding != null) {
            this.ownerNameDisplayer.unbindViews();
            this.binding = null;
        }
        super.onDestroyView();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        cancelSetHomeLocation();
        this.homeLocationExecutor.shutdownNow();
        super.onDestroy();
    }

    public void onOwnerProfileButton() {
        if (this.parcelData != null) {
            ParcelData parcelData = this.parcelData;
            Intrinsics.checkNotNull(parcelData);
            if (parcelData.getIsGroupOwnedField()) {
                DetailsActivity.Companion companion = DetailsActivity.INSTANCE;
                FragmentActivity fragmentActivityRequireActivity = requireActivity();
                Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
                companion.showEmbeddedDetails(fragmentActivityRequireActivity, GroupProfileFragment.class, ChatterReloadableFragment.INSTANCE.makeSelection(this.ownerNameDisplayer.getChatterID()));
                return;
            }
            DetailsActivity.Companion companion2 = DetailsActivity.INSTANCE;
            FragmentActivity fragmentActivityRequireActivity2 = requireActivity();
            Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity2, "requireActivity(...)");
            companion2.showEmbeddedDetails(fragmentActivityRequireActivity2, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(this.ownerNameDisplayer.getChatterID()));
        }
    }

    public void onParcelMediaPlay() {
        if (this.parcelData != null) {
            ParcelData parcelData = this.parcelData;
            Intrinsics.checkNotNull(parcelData);
            if (Strings.isNullOrEmpty(parcelData.getMediaURL()) || this.userManager == null) {
                return;
            }
            Intent intent = new Intent(requireContext(), (Class<?>) StreamingMediaService.class);
            intent.setAction("com.lumiyaviewer.lumiya.ACTION_PLAY_MEDIA");
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            ActivityUtils.setActiveAgentID(intent, userManager.getUserID());
            intent.putExtra(PARCEL_DATA_KEY, this.parcelData);
            ParcelData parcelData2 = this.parcelData;
            Intrinsics.checkNotNull(parcelData2);
            intent.putExtra(StreamingMediaService.MEDIA_URL_KEY, parcelData2.getMediaURL());
            ParcelData parcelData3 = this.parcelData;
            Intrinsics.checkNotNull(parcelData3);
            intent.putExtra(StreamingMediaService.LOCATION_NAME_KEY, parcelData3.getName());
            StreamingMediaService.Companion companion = StreamingMediaService.INSTANCE;
            Context contextRequireContext = requireContext();
            Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
            companion.startServiceCompat(contextRequireContext, intent);
        }
    }

    public void onParcelMediaStop() {
        Intent intent = new Intent(requireContext(), (Class<?>) StreamingMediaService.class);
        intent.setAction("com.lumiyaviewer.lumiya.ACTION_STOP_MEDIA");
        StreamingMediaService.Companion companion = StreamingMediaService.INSTANCE;
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        companion.startServiceCompat(contextRequireContext, intent);
    }

    public void onSetHomeButton() {
        if (this.agentCircuit.getData() != null) {
            new AlertDialog.Builder(requireContext()).setMessage(R.string.set_home_confirm_title).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda10
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    ParcelPropertiesFragment.onSetHomeButton$lambda$10(ParcelPropertiesFragment.this, dialogInterface, i);
                }
            }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda11
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            }).create().show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onSetHomeButton$lambda$10(ParcelPropertiesFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onSetHomeConfirmed(dialogInterface);
    }

    public void onSimRestartButton() {
        final SLAgentCircuit data = this.agentCircuit.getData();
        if (data != null) {
            new AlertDialog.Builder(requireContext()).setMessage(R.string.restart_region_confirm_title).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda12
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    ParcelPropertiesFragment.onSimRestartButton$lambda$12(ParcelPropertiesFragment.this, data, dialogInterface, i);
                }
            }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.ParcelPropertiesFragment$$ExternalSyntheticLambda13
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            }).setCancelable(true).create().show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onSimRestartButton$lambda$12(ParcelPropertiesFragment this$0, SLAgentCircuit $data, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onSimRestartConfirmed($data, dialogInterface);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        ChatterID userChatterID;
        String description;
        super.onStart();
        UserManager.Companion companion = UserManager.INSTANCE;
        UUIDPool.Companion companion2 = UUIDPool.INSTANCE;
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        this.userManager = companion.getUserManager(companion2.getUUID(arguments.getString("activeAgentUUID")));
        Bundle arguments2 = getArguments();
        Intrinsics.checkNotNull(arguments2);
        this.parcelData = (ParcelData) arguments2.getSerializable(PARCEL_DATA_KEY);
        this.isPlayingMedia.subscribe(StreamingMediaService.isPlayingMedia, SubscriptionSingleKey.Value);
        if (this.userManager != null) {
            SubscriptionData<UUID, SLAgentCircuit> subscriptionData = this.agentCircuit;
            Subscribable<UUID, SLAgentCircuit> subscribableAgentCircuits = UserManager.INSTANCE.agentCircuits();
            UserManager userManager = this.userManager;
            Intrinsics.checkNotNull(userManager);
            subscriptionData.subscribe(subscribableAgentCircuits, userManager.getUserID());
        }
        ParcelPropertiesFragmentBinding b = this.binding;
        if (this.parcelData == null || this.userManager == null || b == null) {
            return;
        }
        ChatterNameDisplayer chatterNameDisplayer = this.ownerNameDisplayer;
        ParcelData parcelData = this.parcelData;
        Intrinsics.checkNotNull(parcelData);
        if (parcelData.getIsGroupOwnedField()) {
            ChatterID.Companion companion3 = ChatterID.INSTANCE;
            UserManager userManager2 = this.userManager;
            Intrinsics.checkNotNull(userManager2);
            UUID userID = userManager2.getUserID();
            ParcelData parcelData2 = this.parcelData;
            Intrinsics.checkNotNull(parcelData2);
            userChatterID = companion3.getGroupChatterID(userID, parcelData2.getOwnerID());
        } else {
            ChatterID.Companion companion4 = ChatterID.INSTANCE;
            UserManager userManager3 = this.userManager;
            Intrinsics.checkNotNull(userManager3);
            UUID userID2 = userManager3.getUserID();
            ParcelData parcelData3 = this.parcelData;
            Intrinsics.checkNotNull(parcelData3);
            userChatterID = companion4.getUserChatterID(userID2, parcelData3.getOwnerID());
        }
        chatterNameDisplayer.setChatterID(userChatterID);
        ImageAssetView imageAssetView = b.parcelImageView;
        ParcelData parcelData4 = this.parcelData;
        Intrinsics.checkNotNull(parcelData4);
        imageAssetView.setAssetID(parcelData4.getSnapshotUUID());
        /* BUILD 9.69: hero hides on known zero
         * snapshot. */
        imageAssetView.setVisibility(
                com.lumiyaviewer.lumiya.ui.common
                        .ProfileCards.visibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.heroVisible(
                                parcelData4
                                        .getSnapshotUUID())));
        TextView textView = b.parcelName;
        ParcelData parcelData5 = this.parcelData;
        Intrinsics.checkNotNull(parcelData5);
        textView.setText(parcelData5.getName());
        TextView textView2 = b.parcelArea;
        ParcelData parcelData6 = this.parcelData;
        Intrinsics.checkNotNull(parcelData6);
        textView2.setText(getString(R.string.parcel_area_format, Integer.valueOf(parcelData6.getArea())));
        TextView textView3 = b.parcelDetailsDesc;
        ParcelData parcelData7 = this.parcelData;
        Intrinsics.checkNotNull(parcelData7);
        if (Strings.isNullOrEmpty(parcelData7.getDescription())) {
            description = getString(R.string.asset_no_description);
        } else {
            ParcelData parcelData8 = this.parcelData;
            Intrinsics.checkNotNull(parcelData8);
            description = parcelData8.getDescription();
        }
        ProfileTextLinkifier.applyTo(textView3, description, this.userManager != null ? this.userManager.getUserID() : null, this.userManager);
        /* BUILD 9.69: empty description card hides
         * instead of "(No description)"; media card
         * test is trim-empty. */
        b.parcelDescriptionCardView.setVisibility(
                com.lumiyaviewer.lumiya.ui.common
                        .ProfileCards.visibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards
                                .textCardVisible(
                                this.parcelData
                                        .getDescription())));
        CardView cardView = b.parcelMediaCardView;
        ParcelData parcelData9 = this.parcelData;
        Intrinsics.checkNotNull(parcelData9);
        cardView.setVisibility(com.lumiyaviewer.lumiya.ui.common.ProfileCards.isBlank(parcelData9.getMediaURL()) ? 8 : 0);
        TextView textView4 = b.parcelMediaUrl;
        ParcelData parcelData10 = this.parcelData;
        Intrinsics.checkNotNull(parcelData10);
        ProfileTextLinkifier.applyTo(textView4, parcelData10.getMediaURL(), this.userManager != null ? this.userManager.getUserID() : null, this.userManager);
        updatePlayingStatus();
        updateSimOptions();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        ImageAssetView imageAssetView;
        cancelSetHomeLocation();
        this.userManager = null;
        this.parcelData = null;
        this.ownerNameDisplayer.setChatterID(null);
        ParcelPropertiesFragmentBinding parcelPropertiesFragmentBinding = this.binding;
        if (parcelPropertiesFragmentBinding != null && (imageAssetView = parcelPropertiesFragmentBinding.parcelImageView) != null) {
            imageAssetView.setAssetID(null);
        }
        this.isPlayingMedia.unsubscribe();
        this.agentCircuit.unsubscribe();
        super.onStop();
    }

    /* JADX INFO: compiled from: ParcelPropertiesFragment.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\b\u0010\t\u001a\u0004\u0018\u00010\nH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u000b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/ParcelPropertiesFragment$Companion;", "", "()V", "PARCEL_DATA_KEY", "", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", ParcelPropertiesFragment.PARCEL_DATA_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ParcelData;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid, ParcelData parcelData) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Bundle bundle = new Bundle();
            bundle.putString("activeAgentUUID", uuid.toString());
            bundle.putSerializable(ParcelPropertiesFragment.PARCEL_DATA_KEY, parcelData);
            return bundle;
        }
    }
}
