package com.lumiyaviewer.lumiya.ui.chat.profiles;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.databinding.UserPickBinding;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.messages.PickInfoReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.manager.AvatarPickKey;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.TeleportProgressDialog;
import com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserPickFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000\u0082\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 82\u00020\u0001:\u00018B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0002J\n\u0010\u000e\u001a\u0004\u0018\u00010\nH\u0002J\u0010\u0010\u000f\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u0011H\u0014J\u0012\u0010\u0012\u001a\u00020\r2\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J\u0018\u0010\u0015\u001a\u00020\r2\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J&\u0010\u001a\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u001b\u001a\u00020\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001e2\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J(\u0010\u001f\u001a\u00020\r2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020\n2\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&H\u0002J\u0010\u0010'\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u0011H\u0014J\b\u0010(\u001a\u00020\rH\u0016J\u0010\u0010)\u001a\u00020*2\u0006\u0010+\u001a\u00020\u0006H\u0016J\u0012\u0010,\u001a\u00020\r2\b\u0010-\u001a\u0004\u0018\u00010\u000bH\u0002J\u0010\u0010.\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u0011H\u0014J0\u0010/\u001a\u00020\r2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020\n2\u0006\u0010-\u001a\u00020\u000b2\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&H\u0002J\b\u00100\u001a\u00020\rH\u0016J\b\u00101\u001a\u00020\rH\u0016J(\u00102\u001a\u00020\r2\u0006\u0010 \u001a\u00020!2\u0006\u00103\u001a\u0002042\u0006\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020&H\u0002J\u0010\u00105\u001a\u00020\r2\u0006\u0010\u0010\u001a\u00020\u0011H\u0014J\b\u00106\u001a\u00020\rH\u0002J\b\u00107\u001a\u00020\rH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u000b0\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00069"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserPickFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "()V", "binding", "Lcom/lumiyaviewer/lumiya/databinding/UserPickBinding;", "menuItemDelete", "Landroid/view/MenuItem;", "menuItemRename", "pickInfo", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/AvatarPickKey;", "Lcom/lumiyaviewer/lumiya/slproto/messages/PickInfoReply;", "deletePick", "", "getPickKey", "onChangePic", "view", "Landroid/view/View;", "onCreate", "bundle", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onDeletePickConfirmed", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "avatarPickKey", "dialogInterface", "Landroid/content/DialogInterface;", "i", "", "onDescEdit", "onDestroyView", "onOptionsItemSelected", "", "menuItem", "onPickInfo", "pickInfoReply", "onSetLocation", "onSetLocationConfirmed", "onStart", "onStop", "onTeleportConfirmed", "lLVector3", "Lcom/lumiyaviewer/lumiya/slproto/types/LLVector3;", "onTeleportToPickClick", "renamePick", "updateMenuItems", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class UserPickFragment extends FragmentWithTitle {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String PICK_ID_KEY = "pickID";
    private UserPickBinding binding;
    private MenuItem menuItemDelete;
    private MenuItem menuItemRename;
    private final SubscriptionData<AvatarPickKey, PickInfoReply> pickInfo = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda7
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            UserPickFragment.pickInfo$lambda$0(UserPickFragment.this, (PickInfoReply) obj);
        }
    }, null, 4, null);

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, AvatarPickKey avatarPickKey) {
        return INSTANCE.makeSelection(uuid, avatarPickKey);
    }

    public UserPickFragment() {
        setArguments(new Bundle());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void pickInfo$lambda$0(UserPickFragment this$0, PickInfoReply obj) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(obj, "obj");
        this$0.onPickInfo(obj);
    }

    private final void deletePick() {
        final UserManager userManager = ActivityUtils.getUserManager(getArguments());
        final AvatarPickKey pickKey = getPickKey();
        if (userManager == null || pickKey == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage(getString(R.string.delete_pick_question)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda10
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserPickFragment.deletePick$lambda$1(UserPickFragment.this, userManager, pickKey, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void deletePick$lambda$1(UserPickFragment this$0, UserManager $userManager, AvatarPickKey $pickKey, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onDeletePickConfirmed($userManager, $pickKey, dialogInterface, i);
    }

    private final AvatarPickKey getPickKey() {
        Bundle arguments = getArguments();
        if (arguments != null) {
            return (AvatarPickKey) arguments.getParcelable(PICK_ID_KEY);
        }
        return null;
    }

    private final void onDeletePickConfirmed(UserManager userManager, AvatarPickKey avatarPickKey, DialogInterface dialogInterface, int i) {
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            modules.getUserProfiles().DeletePick(avatarPickKey.pickID);
            FragmentActivity act = getActivity();
            if (act instanceof DetailsActivity) {
                ((DetailsActivity) act).closeDetailsFragment(this);
            }
        }
        dialogInterface.dismiss();
    }

    private final void onPickInfo(PickInfoReply pickInfoReply) {
        if (pickInfoReply != null) {
            LLVector3d lLVector3d = pickInfoReply.Data_Field.PosGlobal;
            Intrinsics.checkNotNull(lLVector3d);
            Debug.Printf("GlobalPos: got pick global pos %f, %f, %f", Double.valueOf(lLVector3d.x), Double.valueOf(lLVector3d.y), Double.valueOf(lLVector3d.z));
            setTitle(SLMessage.INSTANCE.stringFromVariableOEM(pickInfoReply.Data_Field.Name), null);
        }
        updateMenuItems();
        UserPickBinding b = this.binding;
        if (b == null || pickInfoReply == null) {
            return;
        }
        UserManager pickUserManager = ActivityUtils.getUserManager(getArguments());
        String pickDesc = SLMessage.INSTANCE.stringFromVariableUTF(pickInfoReply.Data_Field.Desc);
        ProfileTextLinkifier.applyTo(b.pickDescription, pickDesc, pickUserManager != null ? pickUserManager.getUserID() : null, pickUserManager);
        /* BUILD 9.69: empty description card hides
         * (Edit button is outside the card); hero
         * hides on known zero snapshot. */
        if (b.pickDescriptionCardView != null) {
            b.pickDescriptionCardView.setVisibility(
                    com.lumiyaviewer.lumiya.ui.common
                            .ProfileCards.visibility(
                            com.lumiyaviewer.lumiya.ui.common
                                    .ProfileCards
                                    .textCardVisible(
                                            pickDesc)));
        }
        b.userPickImageView.setVisibility(
                com.lumiyaviewer.lumiya.ui.common
                        .ProfileCards.visibility(
                        com.lumiyaviewer.lumiya.ui.common
                                .ProfileCards.heroVisible(
                                pickInfoReply.Data_Field
                                        .SnapshotID)));
        b.userPickImageView.setAssetID(pickInfoReply.Data_Field.SnapshotID);
    }

    private final void onSetLocationConfirmed(UserManager userManager, AvatarPickKey avatarPickKey, PickInfoReply pickInfoReply, DialogInterface dialogInterface, int i) {
        LLVector3d agentGlobalPosition;
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null && (agentGlobalPosition = activeAgentCircuit.getAgentGlobalPosition()) != null) {
            Debug.Printf("GlobalPos: setting pick to global pos %f %f %f", Double.valueOf(agentGlobalPosition.x), Double.valueOf(agentGlobalPosition.y), Double.valueOf(agentGlobalPosition.z));
            SLModules modules = activeAgentCircuit.getModules();
            Intrinsics.checkNotNull(modules);
            SLUserProfiles userProfiles = modules.getUserProfiles();
            UUID uuid = avatarPickKey.pickID;
            UUID uuid2 = pickInfoReply.Data_Field.CreatorID;
            Intrinsics.checkNotNull(uuid2);
            UUID uuid3 = pickInfoReply.Data_Field.ParcelID;
            Intrinsics.checkNotNull(uuid3);
            String strStringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(pickInfoReply.Data_Field.Name);
            String strStringFromVariableUTF = SLMessage.INSTANCE.stringFromVariableUTF(pickInfoReply.Data_Field.Desc);
            UUID uuid4 = pickInfoReply.Data_Field.SnapshotID;
            Intrinsics.checkNotNull(uuid4);
            userProfiles.UpdatePickInfo(uuid, uuid2, uuid3, strStringFromVariableOEM, strStringFromVariableUTF, uuid4, agentGlobalPosition, pickInfoReply.Data_Field.SortOrder, pickInfoReply.Data_Field.Enabled);
        }
        dialogInterface.dismiss();
        Toast.makeText(getContext(), R.string.pick_location_set, 0).show();
    }

    private final void onTeleportConfirmed(UserManager userManager, LLVector3 lLVector3, DialogInterface dialogInterface, int i) {
        dialogInterface.dismiss();
        SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
        if (activeAgentCircuit != null) {
            Context contextRequireContext = requireContext();
            Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
            new TeleportProgressDialog(contextRequireContext, userManager, R.string.teleporting_progress_message).show();
            activeAgentCircuit.TeleportToGlobalPosition(lLVector3);
        }
    }

    private final void renamePick() {
        final UserManager userManager = ActivityUtils.getUserManager(getArguments());
        final AvatarPickKey pickKey = getPickKey();
        final PickInfoReply data = this.pickInfo.getData();
        if (userManager == null || pickKey == null || data == null) {
            return;
        }
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        TextFieldDialogBuilder textFieldDialogBuilder = new TextFieldDialogBuilder(contextRequireContext);
        String string = getString(R.string.pick_rename_title);
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        textFieldDialogBuilder.setTitle(string);
        textFieldDialogBuilder.setDefaultText(SLMessage.INSTANCE.stringFromVariableOEM(data.Data_Field.Name));
        textFieldDialogBuilder.setOnTextEnteredListener(new TextFieldDialogBuilder.OnTextEnteredListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment.renamePick.1
            @Override // com.lumiyaviewer.lumiya.ui.common.TextFieldDialogBuilder.OnTextEnteredListener
            public void onTextEntered(String str) {
                Intrinsics.checkNotNullParameter(str, "str");
                UserPickFragment.INSTANCE.updatePickName(userManager, pickKey, data, str);
            }
        });
        textFieldDialogBuilder.show();
    }

    private final void updateMenuItems() {
        boolean z = false;
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        AvatarPickKey pickKey = getPickKey();
        if (userManager != null && pickKey != null) {
            z = Intrinsics.areEqual(userManager.getUserID(), pickKey.avatarID);
        }
        if (this.menuItemRename != null) {
            MenuItem menuItem = this.menuItemRename;
            Intrinsics.checkNotNull(menuItem);
            menuItem.setVisible(z);
        }
        if (this.menuItemDelete != null) {
            MenuItem menuItem2 = this.menuItemDelete;
            Intrinsics.checkNotNull(menuItem2);
            menuItem2.setVisible(z);
        }
    }

    protected void onChangePic(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        AvatarPickKey pickKey = getPickKey();
        PickInfoReply data = this.pickInfo.getData();
        if (userManager == null || pickKey == null || data == null) {
            return;
        }
        Bundle bundle = new Bundle();
        bundle.putParcelable("oldPickData", data);
        requireContext().startActivity(InventoryActivity.INSTANCE.makeSelectActionIntent(requireContext(), userManager.getUserID(), InventoryActivity.SelectAction.applyPickImage, bundle, SLAssetType.AT_TEXTURE));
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
        menuInflater.inflate(R.menu.pick_menu, menu);
        this.menuItemRename = menu.findItem(R.id.item_pick_rename);
        this.menuItemDelete = menu.findItem(R.id.item_pick_delete);
        updateMenuItems();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        super.onCreateView(layoutInflater, viewGroup, bundle);
        UserPickBinding b = UserPickBinding.inflate(layoutInflater, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(b, "inflate(...)");
        this.binding = b;
        b.changePicButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserPickFragment.onCreateView$lambda$3(UserPickFragment.this, view);
            }
        });
        b.userPickDescEditButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserPickFragment.onCreateView$lambda$4(UserPickFragment.this, view);
            }
        });
        b.userPickSetLocationButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserPickFragment.onCreateView$lambda$5(UserPickFragment.this, view);
            }
        });
        b.userPickTeleportButton.setOnClickListener(new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda6
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                UserPickFragment.onCreateView$lambda$6(UserPickFragment.this, view);
            }
        });
        b.userPickImageView.setAlignTop(true);
        b.userPickImageView.setVerticalFit(true);
        /* BUILD 9.60: pick image tap = full screen. */
        com.lumiyaviewer.lumiya.ui.common.ProfileImageViewer.attach(b.userPickImageView);
        return b.getRoot();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$3(UserPickFragment this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onChangePic(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$4(UserPickFragment this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onDescEdit(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$5(UserPickFragment this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onSetLocation(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$6(UserPickFragment this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onTeleportToPickClick(view);
    }

    protected void onDescEdit(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        AvatarPickKey pickKey = getPickKey();
        if (userManager == null || pickKey == null) {
            return;
        }
        DetailsActivity.Companion companion = DetailsActivity.INSTANCE;
        FragmentActivity fragmentActivityRequireActivity = requireActivity();
        Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
        companion.showEmbeddedDetails(fragmentActivityRequireActivity, PickDescriptionEditFragment.class, PickDescriptionEditFragment.INSTANCE.makeSelection(ChatterID.INSTANCE.getUserChatterID(userManager.getUserID(), pickKey.avatarID), pickKey));
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        this.binding = null;
        super.onDestroyView();
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        switch (menuItem.getItemId()) {
            case R.id.item_pick_delete /* com.lumiyaviewer.lumiya.R.id.item_pick_delete */:
                deletePick();
                break;
            case R.id.item_pick_rename /* com.lumiyaviewer.lumiya.R.id.item_pick_rename */:
                renamePick();
                break;
        }
        return super.onOptionsItemSelected(menuItem);
    }

    protected void onSetLocation(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        final UserManager userManager = ActivityUtils.getUserManager(getArguments());
        final AvatarPickKey pickKey = getPickKey();
        final PickInfoReply data = this.pickInfo.getData();
        if (userManager == null || pickKey == null || data == null) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage(getString(R.string.set_pick_location_question)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserPickFragment.onSetLocation$lambda$7(UserPickFragment.this, userManager, pickKey, data, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onSetLocation$lambda$7(UserPickFragment this$0, UserManager $userManager, AvatarPickKey $pickKey, PickInfoReply $data, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onSetLocationConfirmed($userManager, $pickKey, $data, dialogInterface, i);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        setTitle(getString(R.string.name_loading_title), null);
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager == null) {
            this.pickInfo.unsubscribe();
            return;
        }
        AvatarPickKey pickKey = getPickKey();
        UUID userID = userManager.getUserID();
        Intrinsics.checkNotNull(pickKey);
        boolean equals = Intrinsics.areEqual(userID, pickKey.avatarID);
        UserPickBinding b = this.binding;
        if (b != null) {
            b.userPickDescEditButton.setVisibility(equals ? 0 : 8);
            b.changePicButton.setVisibility(equals ? 0 : 8);
            b.userPickSetLocationButton.setVisibility(equals ? 0 : 8);
        }
        this.pickInfo.subscribe(userManager.getAvatarPickInfos().getPool(), pickKey);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        this.pickInfo.unsubscribe();
        super.onStop();
    }

    protected void onTeleportToPickClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        final UserManager userManager = ActivityUtils.getUserManager(getArguments());
        PickInfoReply data = this.pickInfo.getData();
        if (data == null || userManager == null) {
            return;
        }
        LLVector3d lLVector3d = data.Data_Field.PosGlobal;
        Intrinsics.checkNotNull(lLVector3d);
        float f = (float) lLVector3d.x;
        LLVector3d lLVector3d2 = data.Data_Field.PosGlobal;
        Intrinsics.checkNotNull(lLVector3d2);
        float f2 = (float) lLVector3d2.y;
        LLVector3d lLVector3d3 = data.Data_Field.PosGlobal;
        Intrinsics.checkNotNull(lLVector3d3);
        final LLVector3 lLVector3 = new LLVector3(f, f2, (float) lLVector3d3.z);
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setMessage(requireActivity().getString(R.string.teleport_pick_confirm_title)).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda8
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                UserPickFragment.onTeleportToPickClick$lambda$9(UserPickFragment.this, userManager, lLVector3, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.chat.profiles.UserPickFragment$$ExternalSyntheticLambda9
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onTeleportToPickClick$lambda$9(UserPickFragment this$0, UserManager $userManager, LLVector3 lLVector3, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(lLVector3, "$lLVector3");
        Intrinsics.checkNotNull(dialogInterface);
        this$0.onTeleportConfirmed($userManager, lLVector3, dialogInterface, i);
    }

    /* JADX INFO: compiled from: UserPickFragment.kt */
    @Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0007J(\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0004H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/profiles/UserPickFragment$Companion;", "", "()V", "PICK_ID_KEY", "", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "avatarPickKey", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/AvatarPickKey;", "updatePickName", "", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "pickInfoReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/PickInfoReply;", "str", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid, AvatarPickKey avatarPickKey) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Intrinsics.checkNotNullParameter(avatarPickKey, "avatarPickKey");
            Bundle bundle = new Bundle();
            bundle.putString("activeAgentUUID", uuid.toString());
            bundle.putParcelable(UserPickFragment.PICK_ID_KEY, avatarPickKey);
            return bundle;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public final void updatePickName(UserManager userManager, AvatarPickKey avatarPickKey, PickInfoReply pickInfoReply, String str) {
            SLAgentCircuit activeAgentCircuit = userManager.getActiveAgentCircuit();
            if (activeAgentCircuit != null) {
                SLModules modules = activeAgentCircuit.getModules();
                Intrinsics.checkNotNull(modules);
                SLUserProfiles userProfiles = modules.getUserProfiles();
                UUID uuid = avatarPickKey.pickID;
                UUID uuid2 = pickInfoReply.Data_Field.CreatorID;
                Intrinsics.checkNotNull(uuid2);
                UUID uuid3 = pickInfoReply.Data_Field.ParcelID;
                Intrinsics.checkNotNull(uuid3);
                String strStringFromVariableUTF = SLMessage.INSTANCE.stringFromVariableUTF(pickInfoReply.Data_Field.Desc);
                UUID uuid4 = pickInfoReply.Data_Field.SnapshotID;
                Intrinsics.checkNotNull(uuid4);
                LLVector3d lLVector3d = pickInfoReply.Data_Field.PosGlobal;
                Intrinsics.checkNotNull(lLVector3d);
                userProfiles.UpdatePickInfo(uuid, uuid2, uuid3, str, strStringFromVariableUTF, uuid4, lLVector3d, pickInfoReply.Data_Field.SortOrder, pickInfoReply.Data_Field.Enabled);
            }
        }
    }
}
