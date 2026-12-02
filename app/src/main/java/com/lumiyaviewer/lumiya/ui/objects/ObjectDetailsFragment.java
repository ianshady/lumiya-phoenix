package com.lumiyaviewer.lumiya.ui.objects;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentActivity;
import com.firestorm.build.BuildPrimitiveState;
import com.firestorm.build.BuildToolController;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.chat.generic.OnChatEventListener;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.finance.SLFinancialInfo;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteListEntry;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.MuteType;
import com.lumiyaviewer.lumiya.slproto.modules.mutelist.SLMuteList;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.RLVController;
import com.lumiyaviewer.lumiya.slproto.objects.PayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSource;
import com.lumiyaviewer.lumiya.slproto.users.chatsrc.ChatMessageSourceObject;
import com.lumiyaviewer.lumiya.slproto.users.manager.MyAvatarState;
import com.lumiyaviewer.lumiya.slproto.users.manager.ObjectsManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import com.lumiyaviewer.lumiya.ui.chat.profiles.UserProfileFragment;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ChatterNameDisplayer;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import java.util.Arrays;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: ObjectDetailsFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000À\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b \b\u0016\u0018\u0000 s2\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u0004:\u0001sB\u0005¢\u0006\u0002\u0010\u0005J&\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020\t2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020!2\u0006\u0010#\u001a\u00020!J\b\u0010$\u001a\u00020\u001eH\u0002J\u0006\u0010%\u001a\u00020\u000bJ\n\u0010&\u001a\u0004\u0018\u00010'H\u0002J\u0010\u0010(\u001a\u00020\u001e2\u0006\u0010)\u001a\u00020*H\u0016J\u0012\u0010+\u001a\u00020\u001e2\b\u0010,\u001a\u0004\u0018\u00010-H\u0016J\u0018\u0010.\u001a\u00020\u001e2\u0006\u0010/\u001a\u0002002\u0006\u00101\u001a\u000202H\u0016J$\u00103\u001a\u00020*2\u0006\u00104\u001a\u0002052\b\u00106\u001a\u0004\u0018\u0001072\b\u0010,\u001a\u0004\u0018\u00010-H\u0016J\b\u00108\u001a\u00020\u001eH\u0016J\b\u00109\u001a\u00020\u001eH\u0016J\u0010\u0010:\u001a\u00020\u001e2\u0006\u0010;\u001a\u00020<H\u0002J\u0010\u0010=\u001a\u00020>2\u0006\u0010?\u001a\u00020\u0011H\u0016J\b\u0010@\u001a\u00020\u001eH\u0016J\b\u0010A\u001a\u00020\u001eH\u0016J\b\u0010B\u001a\u00020\u001eH\u0016J\b\u0010C\u001a\u00020\u001eH\u0016J\b\u0010D\u001a\u00020\u001eH\u0002J\u0010\u0010E\u001a\u00020\u001e2\u0006\u0010F\u001a\u00020\tH\u0002J\u0010\u0010G\u001a\u00020\u001e2\u0006\u0010F\u001a\u00020\tH\u0002J,\u0010H\u001a\u00020I2\u0006\u0010J\u001a\u00020\t2\b\b\u0002\u0010K\u001a\u00020!2\b\b\u0002\u0010L\u001a\u00020!2\b\b\u0002\u0010M\u001a\u00020!J\u0016\u0010N\u001a\u00020\u001e2\u0006\u0010O\u001a\u00020\t2\u0006\u0010P\u001a\u00020QJ\u001c\u0010R\u001a\u00020\u001e2\b\u0010S\u001a\u0004\u0018\u00010T2\b\u0010,\u001a\u0004\u0018\u00010-H\u0016J\b\u0010U\u001a\u00020\u001eH\u0002J\u0010\u0010V\u001a\u00020\u001e2\u0006\u0010F\u001a\u00020\tH\u0002J\b\u0010W\u001a\u00020\u001eH\u0002J\b\u0010X\u001a\u00020\u001eH\u0002J\u0010\u0010Y\u001a\u00020\u001e2\u0006\u0010Z\u001a\u00020\u0019H\u0002J\b\u0010[\u001a\u00020\u001eH\u0002J\b\u0010\\\u001a\u00020\u001eH\u0002J\b\u0010]\u001a\u00020\u001eH\u0002J\b\u0010^\u001a\u00020\u001eH\u0002JN\u0010_\u001a\u00020\u001e2\u0006\u0010`\u001a\u00020!2\u0006\u0010a\u001a\u00020!2\u0006\u0010b\u001a\u00020!2\u0006\u0010c\u001a\u00020!2\u0006\u0010d\u001a\u00020!2\u0006\u0010e\u001a\u00020!2\u0006\u0010f\u001a\u00020!2\u0006\u0010g\u001a\u00020!2\u0006\u0010h\u001a\u00020!Jf\u0010i\u001a\u00020\u001e2\u0006\u0010O\u001a\u00020\t2\u0006\u0010j\u001a\u00020Q2\b\b\u0002\u0010k\u001a\u00020Q2\b\b\u0002\u0010l\u001a\u00020!2\b\b\u0002\u0010m\u001a\u00020!2\b\b\u0002\u0010n\u001a\u00020!2\b\b\u0002\u0010o\u001a\u00020!2\b\b\u0002\u0010p\u001a\u00020!2\b\b\u0002\u0010q\u001a\u00020!2\b\b\u0002\u0010r\u001a\u00020>R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0010\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0015\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00160\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0018\u001a\u000e\u0012\u0004\u0012\u00020\t\u0012\u0004\u0012\u00020\u00190\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001a\u001a\u0004\u0018\u00010\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectDetailsFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/ui/common/ReloadableFragment;", "Landroid/view/View$OnClickListener;", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor$OnLoadableDataChangedListener;", "()V", "balanceSubscription", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "", "buildToolController", "Lcom/firestorm/build/BuildToolController;", "chatEventListener", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/OnChatEventListener;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "menuItemObjectBlock", "Landroid/view/MenuItem;", "menuItemObjectDelete", "menuItemObjectTake", "menuItemObjectTakeCopy", "myAvatarState", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/MyAvatarState;", "objectLocalID", "objectProfile", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "objectProfileData", "ownerNameDisplayer", "Lcom/lumiyaviewer/lumiya/ui/common/ChatterNameDisplayer;", "applyGizmoTransform", "", "mode", "dx", "", "dy", "dz", "buyObject", "getBuildToolController", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "onClick", "view", "Landroid/view/View;", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onDestroyView", "onLoadableDataChanged", "onObjectChatEvent", "sLChatEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "onOptionsItemSelected", "", "menuItem", "onPause", "onResume", "onStart", "onStop", "openObjectContents", "payObject", "i", "payObjectQuick", "rezPrimitive", "Lcom/firestorm/build/BuildPrimitiveState;", "shapeType", "x", "y", "z", "selectTextureFromInventory", "faceIndex", "inventoryItemId", "", "setFragmentArgs", "intent", "Landroid/content/Intent;", "showDeadObject", "showObject", "showObjectNotLoaded", "showObjectOwnerInfo", "showObjectProfile", "sLObjectProfileData", "sitOnObject", "standUp", "touchObject", "updateOptionsMenu", "updateShapeParameters", "cutStart", "cutEnd", "twistStart", "twistEnd", "hollow", "taperX", "taperY", "shearX", "shearY", "updateTexture", "textureId", "colorHex", "scaleU", "scaleV", "offsetU", "offsetV", "rotationDeg", "glow", "fullbright", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectDetailsFragment extends FragmentWithTitle implements ReloadableFragment, View.OnClickListener, LoadableMonitor.OnLoadableDataChangedListener {
    private static final String LOCAL_ID_KEY = "localID";
    private MenuItem menuItemObjectBlock;
    private MenuItem menuItemObjectDelete;
    private MenuItem menuItemObjectTake;
    private MenuItem menuItemObjectTakeCopy;
    private int objectLocalID;
    private SLObjectProfileData objectProfileData;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final int[] objectPayButtons = {R.id.object_pay_button1, R.id.object_pay_button2, R.id.object_pay_button3, R.id.object_pay_button4};
    private final BuildToolController buildToolController = new BuildToolController();
    private final SubscriptionData<Integer, SLObjectProfileData> objectProfile = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<SubscriptionSingleKey, Integer> balanceSubscription = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final SubscriptionData<SubscriptionSingleKey, MyAvatarState> myAvatarState = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), null, null, 6, null);
    private final LoadableMonitor loadableMonitor = new LoadableMonitor(this.objectProfile).withOptionalLoadables(this.balanceSubscription, this.myAvatarState).withDataChangedListener(this);
    private final ChatterNameDisplayer ownerNameDisplayer = new ChatterNameDisplayer();
    private final OnChatEventListener chatEventListener = new OnChatEventListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment$$ExternalSyntheticLambda6
        @Override // com.lumiyaviewer.lumiya.slproto.chat.generic.OnChatEventListener
        public final void onChatEvent(SLChatEvent sLChatEvent) {
            ObjectDetailsFragment.chatEventListener$lambda$0(ObjectDetailsFragment.this, sLChatEvent);
        }
    };

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, int i) {
        return INSTANCE.makeSelection(uuid, i);
    }

    public final BuildToolController getBuildToolController() {
        return this.buildToolController;
    }

    public static /* synthetic */ BuildPrimitiveState rezPrimitive$default(ObjectDetailsFragment objectDetailsFragment, int i, float f, float f2, float f3, int i2, Object obj) {
        if (obj != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: rezPrimitive");
        }
        if ((i2 & 2) != 0) {
            f = 0.0f;
        }
        if ((i2 & 4) != 0) {
            f2 = 0.0f;
        }
        if ((i2 & 8) != 0) {
            f3 = 0.0f;
        }
        return objectDetailsFragment.rezPrimitive(i, f, f2, f3);
    }

    public final BuildPrimitiveState rezPrimitive(int shapeType, float x, float y, float z) {
        return this.buildToolController.createPrim(shapeType, x, y, z);
    }

    public final void applyGizmoTransform(int mode, float dx, float dy, float dz) {
        this.buildToolController.onGizmoTransform(mode, dx, dy, dz);
    }

    public static /* synthetic */ void updateTexture$default(ObjectDetailsFragment objectDetailsFragment, int i, String str, String str2, float f, float f2, float f3, float f4, float f5, float f6, boolean z, int i2, Object obj) {
        if (obj != null) {
            throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: updateTexture");
        }
        objectDetailsFragment.updateTexture(i, str, (i2 & 4) != 0 ? "#FFFFFFFF" : str2, (i2 & 8) != 0 ? 1.0f : f, (i2 & 16) != 0 ? 1.0f : f2, (i2 & 32) != 0 ? 0.0f : f3, (i2 & 64) != 0 ? 0.0f : f4, (i2 & 128) != 0 ? 0.0f : f5, (i2 & 256) != 0 ? 0.0f : f6, (i2 & 512) != 0 ? false : z);
    }

    public final void updateTexture(int faceIndex, String textureId, String colorHex, float scaleU, float scaleV, float offsetU, float offsetV, float rotationDeg, float glow, boolean fullbright) {
        Intrinsics.checkNotNullParameter(textureId, "textureId");
        Intrinsics.checkNotNullParameter(colorHex, "colorHex");
        this.buildToolController.updateTextureParameters(faceIndex, textureId, colorHex, scaleU, scaleV, offsetU, offsetV, rotationDeg, glow, fullbright);
    }

    public final void selectTextureFromInventory(int faceIndex, String inventoryItemId) {
        Intrinsics.checkNotNullParameter(inventoryItemId, "inventoryItemId");
        this.buildToolController.pickTextureFromInventory(faceIndex, inventoryItemId);
    }

    public final void updateShapeParameters(float cutStart, float cutEnd, float twistStart, float twistEnd, float hollow, float taperX, float taperY, float shearX, float shearY) {
        this.buildToolController.updateShapeParameters(cutStart, cutEnd, twistStart, twistEnd, hollow, taperX, taperY, shearX, shearY);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void chatEventListener$lambda$0(ObjectDetailsFragment this$0, SLChatEvent sLChatEvent) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLChatEvent, "sLChatEvent");
        this$0.onObjectChatEvent(sLChatEvent);
    }

    private final void buyObject() {
        FragmentActivity activity;
        final SLObjectProfileData sLObjectProfileData = this.objectProfileData;
        final UserManager userManager = getUserManager();
        final int i = this.objectLocalID;
        if (sLObjectProfileData == null || userManager == null || (activity = getActivity()) == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String string = getString(R.string.object_buy_confirm);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        String str = String.format(string, Arrays.copyOf(new Object[]{sLObjectProfileData.name().or(getString(R.string.object_name_loading)), Integer.valueOf(sLObjectProfileData.getSalePrice())}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        builder.setMessage(str).setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                ObjectDetailsFragment.buyObject$lambda$1(userManager, i, sLObjectProfileData, dialogInterface, i2);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                dialogInterface.cancel();
            }
        });
        builder.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void buyObject$lambda$1(UserManager $userManager, int $i, SLObjectProfileData $sLObjectProfileData, DialogInterface dialogInterface, int i) {
        SLAgentCircuit activeAgentCircuit = $userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            activeAgentCircuit.BuyObject($i, $sLObjectProfileData.getSaleType(), $sLObjectProfileData.getSalePrice());
        }
        dialogInterface.dismiss();
    }

    private final UserManager getUserManager() {
        return ActivityUtils.getUserManager(getArguments());
    }

    /* JADX INFO: compiled from: ObjectDetailsFragment.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0015\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectDetailsFragment$Companion;", "", "()V", "LOCAL_ID_KEY", "", "objectPayButtons", "", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "i", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid, int i) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, uuid);
            bundle.putInt(ObjectDetailsFragment.LOCAL_ID_KEY, i);
            return bundle;
        }
    }

    private final void openObjectContents() {
        FragmentActivity act;
        UserManager userManager = getUserManager();
        SLObjectProfileData profileData = this.objectProfileData;
        if (profileData == null || this.objectLocalID == 0 || userManager == null || (act = getActivity()) == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(act, TaskInventoryFragment.class, TaskInventoryFragment.INSTANCE.makeSelection(userManager.getUserID(), profileData.getObjectUUIDValue(), this.objectLocalID));
    }

    private final void payObject(final int i) {
        FragmentActivity activity;
        final SLObjectProfileData sLObjectProfileData = this.objectProfileData;
        final UserManager userManager = getUserManager();
        if (sLObjectProfileData == null || userManager == null || (activity = getActivity()) == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String string = getString(R.string.object_pay_confirm);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        String str = String.format(string, Arrays.copyOf(new Object[]{sLObjectProfileData.name().or(getString(R.string.object_name_loading)), Integer.valueOf(i)}, 2));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        builder.setMessage(str).setCancelable(false).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                ObjectDetailsFragment.payObject$lambda$3(userManager, sLObjectProfileData, i, dialogInterface, i2);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                dialogInterface.cancel();
            }
        });
        builder.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void payObject$lambda$3(UserManager $userManager, SLObjectProfileData $sLObjectProfileData, int $i, DialogInterface dialogInterface, int i) {
        SLAgentCircuit activeAgentCircuit = $userManager.getActiveAgentCircuit();
        SLModules modules = activeAgentCircuit != null ? activeAgentCircuit.getModules() : null;
        if (modules != null) {
            SLFinancialInfo financialInfo = modules.getFinancialInfo();
            UUID objectUUIDValue = $sLObjectProfileData.getObjectUUIDValue();
            Intrinsics.checkNotNull(objectUUIDValue);
            financialInfo.DoPayObject(objectUUIDValue, $i);
        }
        dialogInterface.dismiss();
    }

    private final void payObjectQuick(int i) {
        PayInfo payInfo;
        ImmutableList<Integer> immutableListPayPrices;
        SLObjectProfileData profileData = this.objectProfileData;
        if (profileData == null || (payInfo = profileData.getPayInfo()) == null || (immutableListPayPrices = payInfo.payPrices()) == null || i < 0 || i >= immutableListPayPrices.size()) {
            return;
        }
        Integer intValue = immutableListPayPrices.get(i);
        if (intValue != null && intValue.intValue() == 0) {
            return;
        }
        Intrinsics.checkNotNull(intValue);
        payObject(intValue.intValue());
    }

    private final void showDeadObject() {
        View view = getView();
        if (view != null) {
            view.findViewById(R.id.no_object_selected).setVisibility(8);
            view.findViewById(R.id.object_fail_to_load).setVisibility(0);
            View viewFindViewById = view.findViewById(R.id.object_fail_to_load);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById).setText(R.string.object_deleted);
            view.findViewById(R.id.object_details).setVisibility(8);
        }
    }

    private final void showObject(int i) {
        this.objectLocalID = i;
        UserManager userManager = getUserManager();
        if (userManager != null) {
            this.objectProfile.subscribe(userManager.getObjectsManager().getObjectProfile(), Integer.valueOf(i));
            this.myAvatarState.subscribe(userManager.getObjectsManager().myAvatarState(), SubscriptionSingleKey.Value);
            this.balanceSubscription.subscribe(userManager.getBalanceManager().getBalance(), SubscriptionSingleKey.Value);
        }
    }

    private final void showObjectNotLoaded() {
        View view = getView();
        if (view != null) {
            view.findViewById(R.id.no_object_selected).setVisibility(8);
            view.findViewById(R.id.object_fail_to_load).setVisibility(0);
            View viewFindViewById = view.findViewById(R.id.object_fail_to_load);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById).setText(R.string.object_profile_cannot_be_loaded);
            view.findViewById(R.id.object_details).setVisibility(8);
        }
    }

    private final void showObjectOwnerInfo() {
        UUID ownerUUID;
        FragmentActivity act;
        UserManager userManager = getUserManager();
        SLObjectProfileData profileData = this.objectProfileData;
        if (profileData == null || userManager == null || (ownerUUID = profileData.getOwnerUUID()) == null || (act = getActivity()) == null) {
            return;
        }
        DetailsActivity.INSTANCE.showEmbeddedDetails(act, UserProfileFragment.class, UserProfileFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(userManager.getUserID(), ownerUUID)));
    }

    /* JADX WARN: Code duplicated, block: B:80:0x0226  */
    /* JADX WARN: Code duplicated, block: B:81:0x024b  */
    private final void showObjectProfile(SLObjectProfileData sLObjectProfileData) {
        int i;
        Integer data2;
        Integer defaultPayPrice;
        RLVController rlvController;
        this.objectProfileData = sLObjectProfileData;
        View view = getView();
        UserManager userManager = getUserManager();
        if (view != null) {
            view.findViewById(R.id.no_object_selected).setVisibility(8);
            if (sLObjectProfileData.getIsDead()) {
                view.findViewById(R.id.object_fail_to_load).setVisibility(0);
                view.findViewById(R.id.object_details).setVisibility(8);
                View viewFindViewById = view.findViewById(R.id.object_fail_to_load);
                Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
                ((TextView) viewFindViewById).setText(R.string.object_deleted);
            } else {
                view.findViewById(R.id.object_details).setVisibility(0);
                view.findViewById(R.id.object_fail_to_load).setVisibility(8);
                view.findViewById(R.id.object_touch_button).setVisibility(sLObjectProfileData.getIsTouchable() ? 0 : 8);
                View viewFindViewById2 = view.findViewById(R.id.object_touch_button);
                String str = "null cannot be cast to non-null type android.widget.Button";
                Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.Button");
                ((Button) viewFindViewById2).setText(Strings.isNullOrEmpty(sLObjectProfileData.getTouchName()) ? getString(R.string.object_touch_button) : sLObjectProfileData.getTouchName());
                SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
                SLModules modules = activeAgentCircuit != null ? activeAgentCircuit.getModules() : null;
                boolean canSit = (modules == null || (rlvController = modules.getRlvController()) == null) ? false : rlvController.canSit();
                boolean z = false;
                MyAvatarState data = this.myAvatarState.getData();
                if (data != null && data.getIsSittingValue() && data.getSittingOn() == this.objectLocalID) {
                    z = true;
                    canSit = false;
                }
                view.findViewById(R.id.object_sit_button).setVisibility(canSit ? 0 : 8);
                view.findViewById(R.id.object_stand_button).setVisibility(z ? 0 : 8);
                View viewFindViewById3 = view.findViewById(R.id.object_details_name);
                Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.TextView");
                ((TextView) viewFindViewById3).setText(sLObjectProfileData.name().or(getString(R.string.object_name_loading)));
                View viewFindViewById4 = view.findViewById(R.id.object_details_desc);
                Intrinsics.checkNotNull(viewFindViewById4, "null cannot be cast to non-null type android.widget.TextView");
                ((TextView) viewFindViewById4).setText(sLObjectProfileData.description().or(""));
                view.findViewById(R.id.object_owner_card_view).setVisibility(sLObjectProfileData.getOwnerUUID() != null ? 0 : 8);
                view.findViewById(R.id.floating_text_card_view).setVisibility(sLObjectProfileData.floatingText().isPresent() ? 0 : 8);
                View viewFindViewById5 = view.findViewById(R.id.object_hover_text);
                Intrinsics.checkNotNull(viewFindViewById5, "null cannot be cast to non-null type android.widget.TextView");
                ((TextView) viewFindViewById5).setText(sLObjectProfileData.floatingText().or(""));
                view.findViewById(R.id.buy_object_card_view).setVisibility(sLObjectProfileData.getSaleType() != 0 ? 0 : 8);
                View viewFindViewById6 = view.findViewById(R.id.object_buy_details);
                Intrinsics.checkNotNull(viewFindViewById6, "null cannot be cast to non-null type android.widget.TextView");
                ((TextView) viewFindViewById6).setText(getString(R.string.object_buy_price_format, Integer.valueOf(sLObjectProfileData.getSalePrice())));
                Integer data3 = this.balanceSubscription.getData();
                if (data3 != null) {
                    View viewFindViewById7 = view.findViewById(R.id.object_buy_details_balance);
                    Intrinsics.checkNotNull(viewFindViewById7, "null cannot be cast to non-null type android.widget.TextView");
                    ((TextView) viewFindViewById7).setText(getString(R.string.object_balance_format, data3));
                } else {
                    View viewFindViewById8 = view.findViewById(R.id.object_buy_details_balance);
                    Intrinsics.checkNotNull(viewFindViewById8, "null cannot be cast to non-null type android.widget.TextView");
                    ((TextView) viewFindViewById8).setText("");
                }
                PayInfo payInfo = sLObjectProfileData.getIsPayable() ? sLObjectProfileData.getPayInfo() : null;
                if (payInfo != null) {
                    ImmutableList<Integer> immutableListPayPrices = payInfo.payPrices();
                    if (immutableListPayPrices != null) {
                        int visibleCount = 0;
                        int i2 = 0;
                        while (i2 < objectPayButtons.length && i2 < immutableListPayPrices.size()) {
                            Integer intValue = immutableListPayPrices.get(i2);
                            if (intValue == null) {
                                data2 = data3;
                            } else {
                                data2 = data3;
                                if (intValue.intValue() == -2) {
                                    defaultPayPrice = Integer.valueOf(payInfo.getDefaultPayPriceValue());
                                } else {
                                    defaultPayPrice = intValue;
                                }
                                Intrinsics.checkNotNull(defaultPayPrice);
                                if (defaultPayPrice.intValue() <= 0) {
                                    View viewFindViewById9 = view.findViewById(objectPayButtons[i2]);
                                    Intrinsics.checkNotNull(viewFindViewById9, str);
                                    StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                                    String string = getString(R.string.pay_button_format);
                                    Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
                                    String str2 = String.format(string, Arrays.copyOf(new Object[]{defaultPayPrice}, 1));
                                    Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                                    ((Button) viewFindViewById9).setText(str2);
                                    view.findViewById(objectPayButtons[i2]).setVisibility(0);
                                    view.findViewById(objectPayButtons[i2]).setTag(R.id.object_pay_price_tag, defaultPayPrice);
                                    visibleCount++;
                                } else {
                                    view.findViewById(objectPayButtons[i2]).setVisibility(8);
                                    view.findViewById(objectPayButtons[i2]).setTag(R.id.object_pay_price_tag, 0);
                                }
                                i2++;
                                data3 = data2;
                                activeAgentCircuit = activeAgentCircuit;
                                str = str;
                            }
                            defaultPayPrice = intValue;
                            Intrinsics.checkNotNull(defaultPayPrice);
                            if (defaultPayPrice.intValue() <= 0) {
                                View viewFindViewById10 = view.findViewById(objectPayButtons[i2]);
                                Intrinsics.checkNotNull(viewFindViewById10, str);
                                StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
                                String string2 = getString(R.string.pay_button_format);
                                Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
                                String str3 = String.format(string2, Arrays.copyOf(new Object[]{defaultPayPrice}, 1));
                                Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
                                ((Button) viewFindViewById10).setText(str3);
                                view.findViewById(objectPayButtons[i2]).setVisibility(0);
                                view.findViewById(objectPayButtons[i2]).setTag(R.id.object_pay_price_tag, defaultPayPrice);
                                visibleCount++;
                            } else {
                                view.findViewById(objectPayButtons[i2]).setVisibility(8);
                                view.findViewById(objectPayButtons[i2]).setTag(R.id.object_pay_price_tag, 0);
                            }
                            i2++;
                            data3 = data2;
                            activeAgentCircuit = activeAgentCircuit;
                            str = str;
                        }
                        view.findViewById(R.id.object_quick_pay_layout).setVisibility(visibleCount != 0 ? 0 : 8);
                    } else {
                        view.findViewById(R.id.object_quick_pay_layout).setVisibility(8);
                    }
                    if (payInfo.getDefaultPayPriceValue() != -1) {
                        View viewFindViewById11 = view.findViewById(R.id.object_pay_amount);
                        Intrinsics.checkNotNull(viewFindViewById11, "null cannot be cast to non-null type android.widget.EditText");
                        if (Intrinsics.areEqual(((EditText) viewFindViewById11).getText().toString(), "")) {
                            if (payInfo.getDefaultPayPriceValue() > 0) {
                                View viewFindViewById12 = view.findViewById(R.id.object_pay_amount);
                                Intrinsics.checkNotNull(viewFindViewById12, "null cannot be cast to non-null type android.widget.EditText");
                                ((EditText) viewFindViewById12).setText(getString(R.string.object_pay_amount_format, Integer.valueOf(payInfo.getDefaultPayPriceValue())));
                            } else {
                                View viewFindViewById13 = view.findViewById(R.id.object_pay_amount);
                                Intrinsics.checkNotNull(viewFindViewById13, "null cannot be cast to non-null type android.widget.EditText");
                                ((EditText) viewFindViewById13).setText("");
                            }
                        }
                        i = 0;
                        view.findViewById(R.id.object_normal_pay_layout).setVisibility(0);
                    } else {
                        i = 0;
                        view.findViewById(R.id.object_normal_pay_layout).setVisibility(8);
                    }
                    view.findViewById(R.id.pay_object_card_view).setVisibility(i);
                } else {
                    view.findViewById(R.id.pay_object_card_view).setVisibility(8);
                }
            }
        }
        if (userManager != null && !sLObjectProfileData.getIsDead()) {
            if (sLObjectProfileData.getIsPayable() && sLObjectProfileData.getPayInfo() == null) {
                UUID objectUUID = sLObjectProfileData.getObjectUUIDValue();
                SLAgentCircuit activeAgentCircuit2 = userManager.getActiveAgentCircuit();
                if (activeAgentCircuit2 != null && objectUUID != null) {
                    activeAgentCircuit2.DoRequestPayPrice(objectUUID);
                }
            }
            UUID ownerUUID = sLObjectProfileData.getOwnerUUID();
            if (ownerUUID != null) {
                this.ownerNameDisplayer.setChatterID(ChatterID.INSTANCE.getUserChatterID(userManager.getUserID(), ownerUUID));
            }
        }
        updateOptionsMenu();
    }

    private final void sitOnObject() {
        SLAgentCircuit activeAgentCircuit;
        SLModules modules;
        UserManager userManager = getUserManager();
        SLObjectProfileData profileData = this.objectProfileData;
        if (userManager == null || profileData == null || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null || (modules = activeAgentCircuit.getModules()) == null) {
            return;
        }
        modules.getAvatarControl().SitOnObject(profileData.getObjectUUIDValue());
    }

    private final void standUp() {
        SLAgentCircuit activeAgentCircuit;
        SLModules modules;
        UserManager userManager = getUserManager();
        if (userManager == null || this.objectProfileData == null || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null || (modules = activeAgentCircuit.getModules()) == null) {
            return;
        }
        modules.getAvatarControl().Stand();
    }

    private final void touchObject() {
        SLAgentCircuit activeAgentCircuit;
        UserManager userManager = getUserManager();
        if (userManager == null || this.objectLocalID == 0 || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null) {
            return;
        }
        activeAgentCircuit.TouchObject(this.objectLocalID);
    }

    private final void updateOptionsMenu() {
        boolean canTake = false;
        boolean canTakeCopy = false;
        boolean canDelete = false;
        boolean canBlock = false;
        UserManager userManager = getUserManager();
        SLObjectProfileData profileData = this.objectProfileData;
        if (userManager != null && profileData != null && !profileData.getIsDead()) {
            boolean isOwner = Intrinsics.areEqual(userManager.getUserID(), profileData.getOwnerUUID());
            canTake = isOwner;
            canTakeCopy = isOwner && profileData.getIsCopyable();
            canDelete = isOwner;
            canBlock = true;
        }
        MenuItem menuItem = this.menuItemObjectTake;
        if (menuItem != null) {
            menuItem.setVisible(canTake);
        }
        MenuItem menuItem2 = this.menuItemObjectTakeCopy;
        if (menuItem2 != null) {
            menuItem2.setVisible(canTakeCopy);
        }
        MenuItem menuItem3 = this.menuItemObjectDelete;
        if (menuItem3 != null) {
            menuItem3.setVisible(canDelete);
        }
        MenuItem menuItem4 = this.menuItemObjectBlock;
        if (menuItem4 == null) {
            return;
        }
        menuItem4.setVisible(canBlock);
    }

    private final void onObjectChatEvent(SLChatEvent sLChatEvent) {
        Context ctx;
        if (getFragmentVisible()) {
            UserManager userManager = getUserManager();
            ChatMessageSource source = sLChatEvent.getSourceField();
            SLObjectProfileData profileData = this.objectProfileData;
            if (!(source instanceof ChatMessageSourceObject) || profileData == null || userManager == null || !Objects.equal(source.getUuid(), profileData.getObjectUUIDValue()) || (ctx = getContext()) == null) {
                return;
            }
            Toast.makeText(ctx, sLChatEvent.getPlainTextMessage(ctx, userManager, false), 1).show();
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        int id = view.getId();
        int length = objectPayButtons.length;
        for (int i = 0; i < length; i++) {
            if (objectPayButtons[i] == id) {
                payObjectQuick(i);
            }
        }
        switch (id) {
            case R.id.object_button_buy /* com.lumiyaviewer.lumiya.R.id.object_button_buy */:
                buyObject();
                break;
            case R.id.object_contents_button /* com.lumiyaviewer.lumiya.R.id.object_contents_button */:
                openObjectContents();
                break;
            case R.id.object_owner_button /* com.lumiyaviewer.lumiya.R.id.object_owner_button */:
                showObjectOwnerInfo();
                break;
            case R.id.object_pay_button /* com.lumiyaviewer.lumiya.R.id.object_pay_button */:
                try {
                    View view2 = getView();
                    if (view2 != null) {
                        View viewFindViewById = view2.findViewById(R.id.object_pay_amount);
                        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
                        payObject(Integer.parseInt(((EditText) viewFindViewById).getText().toString()));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
                break;
            case R.id.object_sit_button /* com.lumiyaviewer.lumiya.R.id.object_sit_button */:
                sitOnObject();
                break;
            case R.id.object_stand_button /* com.lumiyaviewer.lumiya.R.id.object_stand_button */:
                standUp();
                break;
            case R.id.object_touch_button /* com.lumiyaviewer.lumiya.R.id.object_touch_button */:
                touchObject();
                break;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(menuInflater, "menuInflater");
        super.onCreateOptionsMenu(menu, menuInflater);
        menuInflater.inflate(R.menu.object_details_menu, menu);
        this.menuItemObjectTake = menu.findItem(R.id.item_object_take);
        this.menuItemObjectTakeCopy = menu.findItem(R.id.item_object_take_copy);
        this.menuItemObjectDelete = menu.findItem(R.id.item_object_delete);
        this.menuItemObjectBlock = menu.findItem(R.id.item_object_block);
        updateOptionsMenu();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        Debug.Log("ObjectDetailsFragment: onCreateView called");
        View inflate = layoutInflater.inflate(R.layout.object_details, viewGroup, false);
        this.ownerNameDisplayer.bindViews((TextView) inflate.findViewById(R.id.object_details_owner), (ChatterPicView) inflate.findViewById(R.id.userPicView));
        inflate.findViewById(R.id.no_object_selected).setVisibility(0);
        inflate.findViewById(R.id.object_fail_to_load).setVisibility(8);
        inflate.findViewById(R.id.object_details).setVisibility(8);
        inflate.findViewById(R.id.object_touch_button).setOnClickListener(this);
        inflate.findViewById(R.id.object_sit_button).setOnClickListener(this);
        inflate.findViewById(R.id.object_stand_button).setOnClickListener(this);
        inflate.findViewById(R.id.object_owner_button).setOnClickListener(this);
        inflate.findViewById(R.id.object_button_buy).setOnClickListener(this);
        inflate.findViewById(R.id.object_pay_button).setOnClickListener(this);
        inflate.findViewById(R.id.object_contents_button).setOnClickListener(this);
        for (int i : objectPayButtons) {
            inflate.findViewById(i).setOnClickListener(this);
        }
        final Button button = (Button) inflate.findViewById(R.id.object_pay_button);
        View viewFindViewById = inflate.findViewById(R.id.object_pay_amount);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.EditText");
        ((EditText) viewFindViewById).addTextChangedListener(new TextWatcher() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment.onCreateView.1
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                try {
                    Integer.parseInt(String.valueOf(editable));
                    button.setEnabled(true);
                } catch (NumberFormatException e) {
                    button.setEnabled(false);
                }
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
            }
        });
        Intrinsics.checkNotNull(inflate);
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.ownerNameDisplayer.unbindViews();
        super.onDestroyView();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor.OnLoadableDataChangedListener
    public void onLoadableDataChanged() {
        Throwable error = this.objectProfile.getError();
        SLObjectProfileData data = this.objectProfile.getData();
        if (error instanceof ObjectsManager.ObjectDoesNotExistException) {
            showDeadObject();
        } else if (error != null || data == null) {
            showObjectNotLoaded();
        } else {
            showObjectProfile(data);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        UserManager userManager = getUserManager();
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        int i = arguments.getInt(LOCAL_ID_KEY);
        if (userManager != null && this.objectLocalID != 0) {
            switch (menuItem.getItemId()) {
                case R.id.item_object_block /* com.lumiyaviewer.lumiya.R.id.item_object_block */:
                    final SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
                    final SLObjectProfileData data = this.objectProfile.getData();
                    final String orNull = data != null ? data.name().orNull() : null;
                    if (activeAgentCircuit != null && data != null && orNull != null) {
                        Context context = getContext();
                        Intrinsics.checkNotNull(context);
                        AlertDialog.Builder builder = new AlertDialog.Builder(context);
                        builder.setMessage(R.string.object_block_question);
                        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment$$ExternalSyntheticLambda4
                            @Override // android.content.DialogInterface.OnClickListener
                            public final void onClick(DialogInterface dialogInterface, int i2) {
                                ObjectDetailsFragment.onOptionsItemSelected$lambda$5(activeAgentCircuit, data, orNull, dialogInterface, i2);
                            }
                        });
                        builder.setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectDetailsFragment$$ExternalSyntheticLambda5
                            @Override // android.content.DialogInterface.OnClickListener
                            public final void onClick(DialogInterface dialogInterface, int i2) {
                                dialogInterface.cancel();
                            }
                        });
                        builder.setCancelable(true);
                        builder.create().show();
                    }
                    return true;
                case R.id.item_object_delete /* com.lumiyaviewer.lumiya.R.id.item_object_delete */:
                    Context context2 = getContext();
                    Intrinsics.checkNotNull(context2);
                    ObjectDerezDialog.askForObjectDerez(context2, ObjectDerezDialog.DerezAction.Delete, userManager.getUserID(), i);
                    return true;
                case R.id.item_object_take /* com.lumiyaviewer.lumiya.R.id.item_object_take */:
                    Context context3 = getContext();
                    Intrinsics.checkNotNull(context3);
                    ObjectDerezDialog.askForObjectDerez(context3, ObjectDerezDialog.DerezAction.Take, userManager.getUserID(), i);
                    return true;
                case R.id.item_object_take_copy /* com.lumiyaviewer.lumiya.R.id.item_object_take_copy */:
                    Context context4 = getContext();
                    Intrinsics.checkNotNull(context4);
                    ObjectDerezDialog.askForObjectDerez(context4, ObjectDerezDialog.DerezAction.TakeCopy, userManager.getUserID(), i);
                    return true;
            }
        }
        return super.onOptionsItemSelected(menuItem);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onOptionsItemSelected$lambda$5(SLAgentCircuit $activeAgentCircuit, SLObjectProfileData $data, String $orNull, DialogInterface dialogInterface, int i) {
        SLModules modules = $activeAgentCircuit.getModules();
        Intrinsics.checkNotNull(modules);
        SLMuteList muteList = modules.getMuteList();
        MuteType muteType = MuteType.OBJECT;
        UUID objectUUIDValue = $data.getObjectUUIDValue();
        Intrinsics.checkNotNull(objectUUIDValue);
        muteList.Block(new MuteListEntry(muteType, objectUUIDValue, $orNull, 15));
        dialogInterface.dismiss();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onPause() {
        UserManager userManager = getUserManager();
        if (userManager != null) {
            userManager.getChatterList().getActiveChattersManager().removeObjectMessageListener(this.chatEventListener);
        }
        super.onPause();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        UserManager userManager = getUserManager();
        if (userManager != null) {
            userManager.getChatterList().getActiveChattersManager().addObjectMessageListener(this.chatEventListener, UIThreadExecutor.INSTANCE.getInstance());
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        setTitle(getString(R.string.object_details_caption), null);
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        showObject(arguments.getInt(LOCAL_ID_KEY));
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        this.loadableMonitor.unsubscribeAll();
        this.ownerNameDisplayer.setChatterID(null);
        super.onStop();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ReloadableFragment
    public void setFragmentArgs(Intent intent, Bundle bundle) {
        if (bundle != null) {
            Bundle arguments = getArguments();
            Intrinsics.checkNotNull(arguments);
            arguments.putAll(bundle);
            int i = bundle.getInt(LOCAL_ID_KEY);
            if (getFragmentStarted()) {
                showObject(i);
            }
        }
    }
}
