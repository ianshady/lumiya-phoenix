package com.lumiyaviewer.lumiya.ui.objects;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.google.common.base.Function;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLTaskInventory;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectProfileData;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity;
import com.lumiyaviewer.lumiya.ui.inventory.NotecardEditActivity;
import java.util.HashSet;
import java.util.UUID;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: TaskInventoryFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000|\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 22\u00020\u0001:\u000212B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u000e\u001a\u00020\u000fH\u0002J\u0010\u0010\u0010\u001a\u00020\u000f2\u0006\u0010\u0011\u001a\u00020\u0012H\u0002J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u000fH\u0002J\b\u0010\u0016\u001a\u00020\u0007H\u0002J\n\u0010\u0017\u001a\u0004\u0018\u00010\u0018H\u0002J\n\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0002J\u0010\u0010\u001b\u001a\u00020\u00142\u0006\u0010\u001c\u001a\u00020\u0007H\u0002J\u0012\u0010\u001d\u001a\u00020\u00142\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0016J\u0018\u0010 \u001a\u00020\u00142\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020$H\u0016J&\u0010%\u001a\u0004\u0018\u00010&2\u0006\u0010#\u001a\u00020'2\b\u0010(\u001a\u0004\u0018\u00010)2\b\u0010\u001e\u001a\u0004\u0018\u00010\u001fH\u0016J\u0010\u0010*\u001a\u00020\u00142\u0006\u0010+\u001a\u00020\u0004H\u0002J\u0010\u0010,\u001a\u00020\u000f2\u0006\u0010-\u001a\u00020.H\u0016J\b\u0010/\u001a\u00020\u0014H\u0016J\b\u00100\u001a\u00020\u0014H\u0016R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0005\u001a\u0010\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00040\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u000b0\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\r\u001a\u0010\u0012\u0004\u0012\u00020\u0007\u0012\u0004\u0012\u00020\u000b\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00063"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/TaskInventoryFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "()V", "objectProfileData", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectProfileData;", "objectProfileSubscription", "Lcom/lumiyaviewer/lumiya/react/Subscription;", "", "onObjectProfileData", "Lcom/lumiyaviewer/lumiya/react/Subscription$OnData;", "onTaskInventoryReceived", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLTaskInventory;", "taskInventory", "taskInventorySubscription", "canModifyObject", "", "canModifyObjectContents", "inventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "copyAllToInventory", "", "z", "getObjectLocalID", "getObjectUUID", "Ljava/util/UUID;", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "handleObjectClick", "i", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "inflater", "Landroid/view/MenuInflater;", "onCreateView", "Landroid/view/View;", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "onObjectProfileDataReceived", "sLObjectProfileData", "onOptionsItemSelected", "item", "Landroid/view/MenuItem;", "onStart", "onStop", "AnonymousClass2", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class TaskInventoryFragment extends FragmentWithTitle {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String OBJECT_LOCAL_ID_KEY = "objectLocalId";
    private static final String OBJECT_UUID_KEY = "objectUUID";
    private SLObjectProfileData objectProfileData;
    private Subscription<Integer, SLObjectProfileData> objectProfileSubscription;
    private SLTaskInventory taskInventory;
    private Subscription<Integer, SLTaskInventory> taskInventorySubscription;
    private final Subscription.OnData<SLTaskInventory> onTaskInventoryReceived = new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.objects.TaskInventoryFragment$$ExternalSyntheticLambda2
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            TaskInventoryFragment.onTaskInventoryReceived$lambda$0(TaskInventoryFragment.this, (SLTaskInventory) obj);
        }
    };
    private final Subscription.OnData<SLObjectProfileData> onObjectProfileData = new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.objects.TaskInventoryFragment$$ExternalSyntheticLambda3
        @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
        public final void onData(Object obj) {
            TaskInventoryFragment.onObjectProfileData$lambda$1(TaskInventoryFragment.this, (SLObjectProfileData) obj);
        }
    };

    /* JADX INFO: compiled from: TaskInventoryFragment.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[SLAssetType.values().length];
            try {
                iArr[SLAssetType.AT_LSL_TEXT.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[SLAssetType.AT_NOTECARD.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, UUID uuid2, int i) {
        return INSTANCE.makeSelection(uuid, uuid2, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onTaskInventoryReceived$lambda$0(TaskInventoryFragment this$0, SLTaskInventory sLTaskInventory) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLTaskInventory, "sLTaskInventory");
        this$0.taskInventory = sLTaskInventory;
        View currentView = this$0.getView();
        if (currentView != null) {
            View viewFindViewById = currentView.findViewById(R.id.taskInventoryListView);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.ListView");
            ListAdapter adapter = ((ListView) viewFindViewById).getAdapter();
            if (adapter instanceof TaskInventoryListAdapter) {
                ((TaskInventoryListAdapter) adapter).setData(sLTaskInventory);
            }
            View viewFindViewById2 = currentView.findViewById(R.id.taskInventoryEmptyText);
            Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.TextView");
            ((TextView) viewFindViewById2).setText(R.string.object_contents_empty);
            currentView.findViewById(R.id.taskInventoryLoading).setVisibility(8);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onObjectProfileData$lambda$1(TaskInventoryFragment this$0, SLObjectProfileData sLObjectProfileData) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLObjectProfileData, "sLObjectProfileData");
        this$0.onObjectProfileDataReceived(sLObjectProfileData);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: TaskInventoryFragment.kt */
    @Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0002\b\u0082\u0004\u0018\u00002\u000e\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00030\u0001B\u001d\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nJ\u0014\u0010\u000b\u001a\u0004\u0018\u00010\u00032\b\u0010\f\u001a\u0004\u0018\u00010\u0002H\u0016J(\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u000f\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\b\u0010\f\u001a\u0004\u0018\u00010\u0002R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/TaskInventoryFragment$AnonymousClass2;", "Lcom/google/common/base/Function;", "Ljava/util/UUID;", "Ljava/lang/Void;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "taskID", "", "progressDialog", "Landroid/app/ProgressDialog;", "(Lcom/lumiyaviewer/lumiya/ui/objects/TaskInventoryFragment;Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;ILandroid/app/ProgressDialog;)V", "apply", "uuid", "onCopyComplete", "", "i", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class AnonymousClass2 implements Function<UUID, Void> {
        private final ProgressDialog progressDialog;
        private final int taskID;
        final /* synthetic */ TaskInventoryFragment this$0;
        private final UserManager userManager;

        public AnonymousClass2(TaskInventoryFragment this$0, UserManager userManager, int taskID, ProgressDialog progressDialog) {
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            Intrinsics.checkNotNullParameter(progressDialog, "progressDialog");
            this.this$0 = this$0;
            this.userManager = userManager;
            this.taskID = taskID;
            this.progressDialog = progressDialog;
        }

        @Override // com.google.common.base.Function
        public Void apply(final UUID uuid) {
            Executor uIThreadExecutor = UIThreadExecutor.INSTANCE.getInstance();
            final int i = this.taskID;
            final UserManager userManager = this.userManager;
            final ProgressDialog progressDialog = this.progressDialog;
            uIThreadExecutor.execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.objects.TaskInventoryFragment$AnonymousClass2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    TaskInventoryFragment.AnonymousClass2.apply$lambda$0(AnonymousClass2.this, userManager, i, progressDialog, uuid);
                }
            });
            return null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void apply$lambda$0(AnonymousClass2 this$0, UserManager userManager, int $i, ProgressDialog progressDialog, UUID $uuid) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(userManager, "$userManager");
            Intrinsics.checkNotNullParameter(progressDialog, "$progressDialog");
            this$0.onCopyComplete(userManager, $i, progressDialog, $uuid);
        }

        public final void onCopyComplete(UserManager userManager, int i, ProgressDialog progressDialog, UUID uuid) {
            Intrinsics.checkNotNullParameter(userManager, "userManager");
            Intrinsics.checkNotNullParameter(progressDialog, "progressDialog");
            userManager.getObjectsManager().requestTaskInventoryUpdate(i);
            if (progressDialog.isShowing()) {
                progressDialog.dismiss();
                if (uuid != null) {
                    Debug.Printf("TaskInventory: going to display target folder: %s", uuid);
                    this.this$0.startActivity(InventoryActivity.INSTANCE.makeFolderIntent(this.this$0.getContext(), userManager.getUserID(), uuid));
                }
            }
        }
    }

    private final boolean canModifyObject() {
        UserManager userManager = getUserManager();
        if (this.objectProfileData == null || userManager == null) {
            return false;
        }
        UUID userID = userManager.getUserID();
        SLObjectProfileData sLObjectProfileData = this.objectProfileData;
        Intrinsics.checkNotNull(sLObjectProfileData);
        if (!Intrinsics.areEqual(userID, sLObjectProfileData.getOwnerUUID())) {
            return false;
        }
        SLObjectProfileData sLObjectProfileData2 = this.objectProfileData;
        Intrinsics.checkNotNull(sLObjectProfileData2);
        return sLObjectProfileData2.getIsModifiable();
    }

    private final boolean canModifyObjectContents(SLInventoryEntry inventoryEntry) {
        UserManager userManager = getUserManager();
        if (userManager == null) {
            return false;
        }
        if (Intrinsics.areEqual(userManager.getUserID(), inventoryEntry.ownerUUID)) {
            return (inventoryEntry.ownerMask & 16384) != 0;
        }
        return (inventoryEntry.everyoneMask & 16384) != 0;
    }

    private final void copyAllToInventory(boolean z) {
        SLAgentCircuit activeAgentCircuit;
        SLModules modules;
        boolean z2;
        boolean z3 = false;
        int objectLocalID = getObjectLocalID();
        UserManager userManager = getUserManager();
        SLTaskInventory taskInv = this.taskInventory;
        SLObjectProfileData profileData = this.objectProfileData;
        if (taskInv == null || profileData == null) {
            return;
        }
        if (userManager == null || (activeAgentCircuit = userManager.getActiveAgentCircuit()) == null || (modules = activeAgentCircuit.getModules()) == null) {
            return;
        }
        SLInventory sLInventory = modules.getInventory();
        if (taskInv.entries.size() == 0) {
            return;
        }
        if (Intrinsics.areEqual(userManager.getUserID(), profileData.getOwnerUUID())) {
            if (!z) {
                UnmodifiableIterator<SLInventoryEntry> it = taskInv.entries.iterator();
                Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
                while (true) {
                    z2 = z3;
                    if (!it.hasNext()) {
                        break;
                    } else {
                        z3 = (it.next().ownerMask & 32768) == 0 ? true : z2;
                    }
                }
                if (z2) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
                    builder.setMessage(R.string.object_contents_has_no_copy).setPositiveButton(R.string.object_contents_yes_move, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.TaskInventoryFragment$$ExternalSyntheticLambda0
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i) {
                            TaskInventoryFragment.copyAllToInventory$lambda$2(TaskInventoryFragment.this, dialogInterface, i);
                        }
                    }).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.TaskInventoryFragment$$ExternalSyntheticLambda1
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i) {
                            dialogInterface.dismiss();
                        }
                    });
                    builder.create().show();
                    return;
                }
            }
            String folderName = profileData.name().or(getString(R.string.default_object_contents_folder));
            HashSet hashSet = new HashSet();
            UnmodifiableIterator<SLInventoryEntry> it2 = taskInv.entries.iterator();
            Intrinsics.checkNotNullExpressionValue(it2, "iterator(...)");
            while (it2.hasNext()) {
                hashSet.add(it2.next().uuid);
            }
            Intrinsics.checkNotNull(folderName);
            ProgressDialog progressDialogShow = ProgressDialog.show(getContext(), null, getString(R.string.copying_object_contents), true, true);
            Intrinsics.checkNotNullExpressionValue(progressDialogShow, "show(...)");
            sLInventory.CopyObjectContents(folderName, objectLocalID, hashSet, new AnonymousClass2(this, userManager, objectLocalID, progressDialogShow));
            return;
        }
        Toast.makeText(getActivity(), R.string.object_contents_not_owned, 1).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void copyAllToInventory$lambda$2(TaskInventoryFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.copyAllToInventory(true);
    }

    private final int getObjectLocalID() {
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        return arguments.getInt(OBJECT_LOCAL_ID_KEY);
    }

    private final UUID getObjectUUID() {
        Bundle arguments = getArguments();
        if (arguments == null) {
            return null;
        }
        String str = arguments.getString(OBJECT_UUID_KEY);
        if (str == null) {
            return null;
        }
        try {
            return UUID.fromString(str);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private final UserManager getUserManager() {
        return ActivityUtils.getUserManager(getArguments());
    }

    private final void handleObjectClick(int i) {
        SLInventoryEntry item;
        UserManager userManager = getUserManager();
        View currentView = getView();
        if (currentView == null || userManager == null) {
            return;
        }
        View viewFindViewById = currentView.findViewById(R.id.taskInventoryListView);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.ListView");
        ListAdapter adapter = ((ListView) viewFindViewById).getAdapter();
        if ((adapter instanceof TaskInventoryListAdapter) && i >= 0 && i < adapter.getCount() && (item = ((TaskInventoryListAdapter) adapter).getItem(i)) != null) {
            switch (WhenMappings.$EnumSwitchMapping$0[SLAssetType.INSTANCE.getByType(item.assetType).ordinal()]) {
                case 1:
                    if (canModifyObject() && canModifyObjectContents(item)) {
                        NotecardEditActivity.Companion companion = NotecardEditActivity.INSTANCE;
                        Context context = getContext();
                        Intrinsics.checkNotNull(context);
                        startActivity(companion.createIntent(context, userManager.getUserID(), null, item, true, getObjectUUID(), getObjectLocalID()));
                        break;
                    }
                    break;
                case 2:
                    if (canModifyObject() && canModifyObjectContents(item)) {
                        NotecardEditActivity.Companion companion2 = NotecardEditActivity.INSTANCE;
                        Context context2 = getContext();
                        Intrinsics.checkNotNull(context2);
                        startActivity(companion2.createIntent(context2, userManager.getUserID(), null, item, false, getObjectUUID(), getObjectLocalID()));
                        break;
                    }
                    break;
            }
        }
    }

    private final void onObjectProfileDataReceived(SLObjectProfileData sLObjectProfileData) {
        this.objectProfileData = sLObjectProfileData;
        SLObjectProfileData sLObjectProfileData2 = this.objectProfileData;
        Intrinsics.checkNotNull(sLObjectProfileData2);
        if (sLObjectProfileData2.name().isPresent()) {
            String string = getString(R.string.object_contents_title);
            SLObjectProfileData sLObjectProfileData3 = this.objectProfileData;
            Intrinsics.checkNotNull(sLObjectProfileData3);
            setTitle(string, sLObjectProfileData3.name().or(getString(R.string.object_name_loading)));
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.task_inventory_menu, menu);
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        super.onCreateView(inflater, container, savedInstanceState);
        View inflate = inflater.inflate(R.layout.task_inventory, container, false);
        View viewFindViewById = inflate.findViewById(R.id.taskInventoryListView);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.ListView");
        ListView listView = (ListView) viewFindViewById;
        Context context = inflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        listView.setAdapter((ListAdapter) new TaskInventoryListAdapter(context));
        listView.setEmptyView(inflate.findViewById(android.R.id.empty));
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.TaskInventoryFragment$$ExternalSyntheticLambda4
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                TaskInventoryFragment.onCreateView$lambda$4(TaskInventoryFragment.this, adapterView, view, i, j);
            }
        });
        return inflate;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$4(TaskInventoryFragment this$0, AdapterView adapterView, View view, int position, long j) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.handleObjectClick(position);
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem item) {
        Intrinsics.checkNotNullParameter(item, "item");
        if (item.getItemId() == R.id.item_copy_all) {
            copyAllToInventory(false);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        setTitle(getString(R.string.object_contents_title), null);
        UserManager userManager = getUserManager();
        if (userManager != null) {
            int objectLocalID = getObjectLocalID();
            this.taskInventorySubscription = userManager.getObjectsManager().getObjectTaskInventory().subscribe(Integer.valueOf(objectLocalID), UIThreadExecutor.INSTANCE.getInstance(), this.onTaskInventoryReceived);
            this.objectProfileSubscription = userManager.getObjectsManager().getObjectProfile().subscribe(Integer.valueOf(objectLocalID), UIThreadExecutor.INSTANCE.getInstance(), this.onObjectProfileData);
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        if (this.taskInventorySubscription != null) {
            Subscription<Integer, SLTaskInventory> subscription = this.taskInventorySubscription;
            Intrinsics.checkNotNull(subscription);
            subscription.unsubscribe();
            this.taskInventorySubscription = null;
        }
        if (this.objectProfileSubscription != null) {
            Subscription<Integer, SLObjectProfileData> subscription2 = this.objectProfileSubscription;
            Intrinsics.checkNotNull(subscription2);
            subscription2.unsubscribe();
            this.objectProfileSubscription = null;
        }
        super.onStop();
    }

    /* JADX INFO: compiled from: TaskInventoryFragment.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\"\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\t2\u0006\u0010\u000b\u001a\u00020\fH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/TaskInventoryFragment$Companion;", "", "()V", "OBJECT_LOCAL_ID_KEY", "", "OBJECT_UUID_KEY", "makeSelection", "Landroid/os/Bundle;", "uuid", "Ljava/util/UUID;", "uuid2", "i", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid, UUID uuid2, int i) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            Bundle bundle = new Bundle();
            ActivityUtils.setActiveAgentID(bundle, uuid);
            if (uuid2 != null) {
                bundle.putString(TaskInventoryFragment.OBJECT_UUID_KEY, uuid2.toString());
            }
            bundle.putInt(TaskInventoryFragment.OBJECT_LOCAL_ID_KEY, i);
            return bundle;
        }
    }
}
