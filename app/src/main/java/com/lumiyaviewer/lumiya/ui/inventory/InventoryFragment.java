package com.lumiyaviewer.lumiya.ui.inventory;

import kotlin.text.KtTextDefaults;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Table;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.dao.ChatMessage;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.orm.InventoryQuery;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.Subscription;
import com.lumiyaviewer.lumiya.react.SubscriptionData;
import com.lumiyaviewer.lumiya.react.SubscriptionSingleKey;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.SLAgentCircuit;
import com.lumiyaviewer.lumiya.slproto.SLMessage;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearable;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.chat.SLChatInventoryItemOfferedEvent;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventory;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryType;
import com.lumiyaviewer.lumiya.slproto.messages.AvatarPropertiesReply;
import com.lumiyaviewer.lumiya.slproto.messages.PickInfoReply;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.SLModules;
import com.lumiyaviewer.lumiya.slproto.modules.SLUserProfiles;
import com.lumiyaviewer.lumiya.slproto.types.LLVector3d;
import com.lumiyaviewer.lumiya.slproto.users.manager.InventoryManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.BackButtonHandler;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle;
import com.lumiyaviewer.lumiya.ui.common.LoadingLayout;
import com.lumiyaviewer.lumiya.ui.common.MasterDetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.ReloadableFragment;
import com.lumiyaviewer.lumiya.ui.common.loadmon.LoadableMonitor;
import com.lumiyaviewer.lumiya.utils.UUIDPool;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: InventoryFragment.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\u0082\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0019\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 }2\u00020\u00012\u00020\u0002:\u0001}B\u0005¢\u0006\u0002\u0010\u0003J\u001a\u0010'\u001a\u00020(2\u0006\u0010)\u001a\u00020*2\b\u0010+\u001a\u0004\u0018\u00010,H\u0002J\"\u0010-\u001a\u00020(2\u0006\u0010)\u001a\u00020*2\u0006\u0010.\u001a\u00020\u00152\b\u0010/\u001a\u0004\u0018\u000100H\u0002J\b\u00101\u001a\u00020\u0015H\u0002J\n\u00102\u001a\u0004\u0018\u00010\bH\u0002J\n\u00103\u001a\u0004\u0018\u000104H\u0002J\b\u00105\u001a\u00020\u000eH\u0002J\n\u00106\u001a\u0004\u0018\u000107H\u0002J\n\u00108\u001a\u0004\u0018\u000109H\u0002J\b\u0010:\u001a\u00020\u0015H\u0002J\b\u0010;\u001a\u00020\u0015H\u0002J\b\u0010<\u001a\u00020\u0015H\u0002J\u0010\u0010=\u001a\u00020(2\u0006\u0010>\u001a\u00020\bH\u0002J\u0012\u0010?\u001a\u00020(2\b\u0010@\u001a\u0004\u0018\u00010AH\u0016J\"\u0010B\u001a\u00020(2\u0006\u0010C\u001a\u00020\u00122\u0006\u0010D\u001a\u00020\u00122\b\u0010E\u001a\u0004\u0018\u00010FH\u0016J\u000e\u0010G\u001a\u00020(2\u0006\u0010H\u001a\u00020\tJ\u000e\u0010I\u001a\u00020(2\u0006\u0010J\u001a\u00020\fJ\u0012\u0010K\u001a\u00020(2\b\u0010@\u001a\u0004\u0018\u00010AH\u0016J\u0018\u0010L\u001a\u00020(2\u0006\u0010M\u001a\u00020N2\u0006\u0010O\u001a\u00020PH\u0016J&\u0010Q\u001a\u0004\u0018\u00010R2\u0006\u0010S\u001a\u00020T2\b\u0010U\u001a\u0004\u0018\u00010V2\b\u0010@\u001a\u0004\u0018\u00010AH\u0016J\u000e\u0010W\u001a\u00020(2\u0006\u0010X\u001a\u00020\u000fJ\u0010\u0010Y\u001a\u00020(2\u0006\u0010Z\u001a\u00020[H\u0007J,\u0010\\\u001a\u00020(2\n\u0010]\u001a\u0006\u0012\u0002\b\u00030^2\u0006\u0010_\u001a\u00020R2\u0006\u0010C\u001a\u00020\u00122\u0006\u0010`\u001a\u00020aH\u0002J\u000e\u0010b\u001a\u00020(2\u0006\u0010c\u001a\u00020\u0015J\u0010\u0010d\u001a\u00020\u00152\u0006\u0010e\u001a\u00020\u0013H\u0016J\u0010\u0010f\u001a\u00020(2\u0006\u0010M\u001a\u00020NH\u0016J\u0010\u0010g\u001a\u00020(2\u0006\u0010_\u001a\u00020RH\u0002J\b\u0010h\u001a\u00020(H\u0016J\b\u0010i\u001a\u00020(H\u0016J\u001a\u0010j\u001a\u00020(2\u0012\u0010k\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\"0\u0011J \u0010l\u001a\u00020(2\u0018\u0010m\u001a\u0014\u0012\u0004\u0012\u00020%\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020&0$J\u0018\u0010n\u001a\u00020(2\u0006\u0010)\u001a\u00020*2\u0006\u0010o\u001a\u000207H\u0002J\b\u0010p\u001a\u00020(H\u0002J\u001c\u0010q\u001a\u00020(2\b\u0010E\u001a\u0004\u0018\u00010F2\b\u0010@\u001a\u0004\u0018\u00010AH\u0016J\u0010\u0010r\u001a\u00020(2\b\u0010s\u001a\u0004\u0018\u00010\"J\u0018\u0010t\u001a\u00020(2\u0006\u0010)\u001a\u00020*2\u0006\u0010>\u001a\u00020\bH\u0002J\u0012\u0010u\u001a\u00020(2\b\u0010v\u001a\u0004\u0018\u00010\u000eH\u0002J\b\u0010w\u001a\u00020(H\u0002J\b\u0010x\u001a\u00020(H\u0002J.\u0010y\u001a\u00020(2\b\u0010s\u001a\u0004\u0018\u00010\"2\u0006\u0010z\u001a\u00020{2\b\u0010>\u001a\u0004\u0018\u00010\b2\b\u0010|\u001a\u0004\u0018\u00010\bH\u0002R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\t0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\r\u001a\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000f0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u00130\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u0014\u001a\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\u00150\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001dX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u001fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010 \u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u00150\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R&\u0010!\u001a\u001a\u0012\u0004\u0012\u00020\u000b\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020\"0\u00110\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R,\u0010#\u001a \u0012\u0004\u0012\u00020\u000b\u0012\u0016\u0012\u0014\u0012\u0004\u0012\u00020%\u0012\u0004\u0012\u00020\b\u0012\u0004\u0012\u00020&0$0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006~"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentWithTitle;", "Lcom/lumiyaviewer/lumiya/ui/common/ReloadableFragment;", "()V", "adapter", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFolderAdapter;", "agentCircuit", "Lcom/lumiyaviewer/lumiya/react/SubscriptionData;", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLAgentCircuit;", "clipboardEntry", "Lcom/lumiyaviewer/lumiya/react/SubscriptionSingleKey;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/InventoryManager$InventoryClipboardEntry;", "entryList", "Lcom/lumiyaviewer/lumiya/orm/InventoryQuery;", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryList;", "folderActionMenuItems", "Lcom/google/common/collect/ImmutableMap;", "", "Landroid/view/MenuItem;", "folderLoading", "", "inventoryFragmentHelper", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFragmentHelper;", "itemClickListener", "Landroid/widget/AdapterView$OnItemClickListener;", "loadableMonitor", "Lcom/lumiyaviewer/lumiya/ui/common/loadmon/LoadableMonitor;", "saveAsClickListener", "Landroid/view/View$OnClickListener;", "saveInfo", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySaveInfo;", "searchRunning", "wornAttachments", "", "wornWearables", "Lcom/google/common/collect/Table;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "applyPickImage", "", "sLInventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "pickInfoReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/PickInfoReply;", "applyProfilePic", "z", "avatarPropertiesReply", "Lcom/lumiyaviewer/lumiya/slproto/messages/AvatarPropertiesReply;", "folderActionsVisible", "forTransferToUUID", "getFilterAssetType", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLAssetType;", "getInventoryQuery", "getSelectAction", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryActivity$SelectAction;", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "isForSelectItem", InventoryFragment.IS_MASTER_FRAGMENT, "isSplitScreen", "navigateToFolder", "uuid", "onActivityCreated", "bundle", "Landroid/os/Bundle;", "onActivityResult", "i", "i2", "intent", "Landroid/content/Intent;", "onAgentCircuit", "sLAgentCircuit", "onClipboardEntry", "inventoryClipboardEntry", "onCreate", "onCreateOptionsMenu", "menu", "Landroid/view/Menu;", "menuInflater", "Landroid/view/MenuInflater;", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onInventoryEntryList", "inventoryEntryList", "onInventorySortOrderChanged", "inventorySortOrderChangedEvent", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventorySortOrderChangedEvent;", "onItemClicked", "adapterView", "Landroid/widget/AdapterView;", "view", "j", "", "onLoadingStatusChanged", "bool", "onOptionsItemSelected", "menuItem", "onPrepareOptionsMenu", "onSaveAsClicked", "onStart", "onStop", "onWornAttachmentsChanged", "immutableMap", "onWornWearablesChanged", "table", "performSelectAction", "selectAction", "selectPictureForUpload", "setFragmentArgs", "setSearchString", "str", "shareItem", "showInventoryList", "inventoryQuery", "updateFolderActionItems", "updateLoadingStatus", "uploadImage", "bitmap", "Landroid/graphics/Bitmap;", "uuid2", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InventoryFragment extends FragmentWithTitle implements ReloadableFragment, BackButtonHandler {
    private static final String FOLDER_ID_KEY = "folderID";
    public static final String IS_MASTER_FRAGMENT = "isMasterFragment";
    private static final String IS_SEARCHING_KEY = "isSearching";
    private static final String SEARCH_STRING_KEY = "searchString";
    private InventoryFolderAdapter adapter;
    private final SubscriptionData<UUID, SLAgentCircuit> agentCircuit;
    private final SubscriptionData<SubscriptionSingleKey, InventoryManager.InventoryClipboardEntry> clipboardEntry;
    private final SubscriptionData<InventoryQuery, InventoryEntryList> entryList;
    private ImmutableMap<Integer, MenuItem> folderActionMenuItems;
    private final SubscriptionData<UUID, Boolean> folderLoading;
    private final InventoryFragmentHelper inventoryFragmentHelper = new InventoryFragmentHelper(this);
    private final AdapterView.OnItemClickListener itemClickListener;
    private final LoadableMonitor loadableMonitor;
    private final View.OnClickListener saveAsClickListener;
    private InventorySaveInfo saveInfo;
    // Build 9.38 inventory overhaul Phase 1+2 state. Filter and
    // selection live here (not in InventoryQuery/DB); see
    // InventoryFilterSelection and inventory-overhaul/spec.md.
    private final InventoryFilterSelection.Filter invFilter =
            new InventoryFilterSelection.Filter();
    private final InventoryFilterSelection.Selection invSelection =
            new InventoryFilterSelection.Selection();
    private InventoryEntryList lastEntryList;
    // Build 9.39: an active filter scopes to ALL inventory, not
    // the current folder's direct children (9.38: at root, folders
    // only + folders hidden under worn/recent/type = every filter
    // 0, worn and unworn alike). Global list via the search-style
    // query (contains "" drops the parent condition) plus the
    // search-process subscription that drives the fetch walk.
    private final SubscriptionData<InventoryQuery, InventoryEntryList>
            globalEntryList = new SubscriptionData<>(
                    UIThreadExecutor.INSTANCE.getInstance(),
                    (Subscription.OnData<InventoryEntryList>)
                            list -> onGlobalEntryList(list),
                    null, 4, null);
    private final SubscriptionData<SubscriptionSingleKey, Boolean>
            filterSearchProcess = new SubscriptionData<>(
                    UIThreadExecutor.INSTANCE.getInstance(),
                    null, null, 6, null);
    private InventoryEntryList lastGlobalEntryList;
    private InventoryQuery globalQuery;
    private List<SLInventoryEntry> visibleEntries;
    // Build 9.40: pruned filtered view navigation. While a filter
    // is active the list shows one level of the pruned tree
    // (folders containing matches + direct matches); tapping a
    // folder pushes it here instead of navigateToFolder (which
    // clears filter/selection). Empty stack = inventory root.
    private final List<UUID> filteredFolderStack = new ArrayList<>();
    private final List<String> filteredFolderNames = new ArrayList<>();
    private int filteredMatchCount;
    private Button filterUpButton;
    private Set<UUID> restoredSelectionUuids;
    private View filterBar;
    private TextView filterSummary;
    private Button filterClearButton;
    private View selectionBar;
    private TextView selectionSummary;
    private Button wearSelectedButton;
    private Button addSelectedButton;
    private Button detachSelectedButton;
    private Button deleteSelectedButton;
    // Build 9.55: browsing state preservation. Scroll is
    // captured per view identity (folder / search string /
    // active filter + pruned-folder stack) so wear/add and
    // back navigation return to the same folder at the same
    // place instead of resetting to the top. Anchor is the
    // first visible entry UUID (survives worn-state re-sorts
    // and filter removals); position+offset are the fallback.
    private ListView itemListView;
    private final Map<String, SavedScroll> savedScrolls =
            new HashMap<>();
    private boolean scrollRestorePending;
    // Build 9.58 (R6): anchor held across async data
    // applies, and restore-pending kept armed until
    // loading settles / the worn-set delivery lands.
    private UUID applyAnchorUuid;
    private int applyAnchorOffsetPx;
    private boolean applyAnchorArmed;
    private boolean scrollRestoreAwaitWorn;

    // Build 9.58 (R1/R2): retained browsing state for
    // normal browsing, keyed by agent. Firestorm's
    // inventory panel persists across close/reopen;
    // Phoenix destroyed the activity on Back and
    // re-entry started at root default. The tools
    // fragment writes here on stop/save; a fresh normal
    // entry (or a pane-flip counterpart with empty
    // state) seeds from it. Select/save pickers never
    // read or write it.
    private static UUID retainedAgentId;
    private static Bundle retainedArguments;
    private static Bundle retainedState;

    public static void clearRetainedBrowsingState() {
        retainedAgentId = null;
        retainedArguments = null;
        retainedState = null;
    }

    public static String retainedSearchText(UUID agentId) {
        if (agentId == null || retainedArguments == null
                || !agentId.equals(retainedAgentId)
                || !retainedArguments.getBoolean(
                        IS_SEARCHING_KEY)) {
            return null;
        }
        return retainedArguments.getString(SEARCH_STRING_KEY);
    }

    // Build 9.58 (R1): Back layers, innermost first.
    public static final int BACK_EXIT = 0;
    public static final int BACK_SELECTION = 1;
    public static final int BACK_DRILL = 2;
    public static final int BACK_SEARCH = 3;
    public static final int BACK_FILTER = 4;
    public static final int BACK_FOLDER_UP = 5;

    public static int backLayerDecision(boolean normalMode,
            boolean selectionActive, int drillDepth,
            boolean searching, boolean filterActive,
            boolean folderHasParent) {
        if (!normalMode) {
            return BACK_EXIT;
        }
        if (selectionActive) {
            return BACK_SELECTION;
        }
        if (drillDepth > 0) {
            return BACK_DRILL;
        }
        if (searching) {
            return BACK_SEARCH;
        }
        if (filterActive) {
            return BACK_FILTER;
        }
        if (folderHasParent) {
            return BACK_FOLDER_UP;
        }
        return BACK_EXIT;
    }

    /** Build 9.58 (R3): restored selection UUIDs are
     * complete only when every one was adopted, or the
     * global-scope list delivered (items still missing
     * then are confirmed gone). */
    public static boolean restoredSelectionComplete(
            Set<UUID> restored,
            InventoryFilterSelection.Selection selection,
            boolean globalScopeDelivered) {
        if (restored == null || restored.isEmpty()
                || globalScopeDelivered) {
            return true;
        }
        if (selection == null) {
            return false;
        }
        for (UUID uuid : restored) {
            if (!selection.contains(uuid)) {
                return false;
            }
        }
        return true;
    }

    private static final class SavedScroll {
        final UUID anchorUuid;
        final int position;
        final int offsetPx;
        SavedScroll(UUID anchorUuid, int position, int offsetPx) {
            this.anchorUuid = anchorUuid;
            this.position = position;
            this.offsetPx = offsetPx;
        }
    }

    /** View identity for scroll capture. Search scope wins
     * over folder (query ignores folder while searching);
     * an active filter keys on its description plus the
     * pruned-folder stack, so drilling in/out and returning
     * from an item detail restore each level separately. */
    public static String inventoryScrollKey(String folderId,
            String search, boolean filterActive,
            String filterDescription, List<UUID> filteredStack) {
        StringBuilder key = new StringBuilder();
        if (search != null && !search.trim().isEmpty()) {
            key.append("search:").append(search.trim());
        } else {
            key.append("folder:").append(folderId);
        }
        if (filterActive) {
            key.append("|filter:").append(filterDescription);
        }
        // Build 9.56: the drilled stack separates levels
        // even without a filter (search-only drill), so Up
        // restores the parent level's own scroll.
        if (filteredStack != null) {
            for (UUID id : filteredStack) {
                key.append('/').append(id);
            }
        }
        return key.toString();
    }

    /** Restore position: anchor entry if it is still in the
     * list, else the saved position clamped to the list. */
    public static int resolveInventoryScrollPosition(
            UUID anchorUuid, List<UUID> entryUuids,
            int savedPosition) {
        if (entryUuids == null || entryUuids.isEmpty()) {
            return -1;
        }
        if (anchorUuid != null) {
            int at = entryUuids.indexOf(anchorUuid);
            if (at >= 0) {
                return at;
            }
        }
        return Math.max(0,
                Math.min(savedPosition, entryUuids.size() - 1));
    }

    private String currentScrollKey() {
        Bundle arguments = getArguments();
        String folderId = arguments != null
                ? arguments.getString(FOLDER_ID_KEY) : null;
        return inventoryScrollKey(folderId, searchNameContains(),
                inventoryToolsEnabled() && this.invFilter.isActive(),
                this.invFilter.describe(), this.filteredFolderStack);
    }

    private void captureScroll() {
        if (this.itemListView == null || this.adapter == null
                || this.adapter.getCount() == 0) {
            return;
        }
        int position = this.itemListView.getFirstVisiblePosition();
        if (position < 0) {
            return;
        }
        View first = this.itemListView.getChildAt(0);
        int offset = first != null ? first.getTop()
                - this.itemListView.getPaddingTop() : 0;
        SLInventoryEntry anchor = this.adapter.getItem(position);
        this.savedScrolls.put(currentScrollKey(), new SavedScroll(
                anchor != null ? anchor.uuid : null,
                position, offset));
    }

    private void restoreScrollIfPending() {
        if (isHidden()) {
            return;
        }
        if (!this.scrollRestorePending
                || this.itemListView == null
                || this.adapter == null
                || this.adapter.getCount() == 0) {
            return;
        }
        SavedScroll saved = this.savedScrolls.get(currentScrollKey());
        if (saved != null && saved.anchorUuid != null
                && isInventoryLoading()) {
            // Build 9.58 (R6): partial delivery while the
            // fetch walk is still running -- if the anchor
            // has not arrived yet, keep pending armed
            // instead of consuming it on a clamped guess.
            boolean anchorPresent = false;
            for (int i = 0; i < this.adapter.getCount(); i++) {
                SLInventoryEntry entry = this.adapter.getItem(i);
                if (entry != null
                        && saved.anchorUuid.equals(entry.uuid)) {
                    anchorPresent = true;
                    break;
                }
            }
            if (!anchorPresent) {
                return;
            }
        }
        if (saved == null) {
            // Build 9.56: a level never visited starts at
            // its top, not wherever the previous level left
            // the list.
            this.itemListView.setSelectionFromTop(0, 0);
            this.scrollRestorePending = false;
            return;
        }
        List<UUID> uuids = new ArrayList<>();
        for (int i = 0; i < this.adapter.getCount(); i++) {
            SLInventoryEntry entry = this.adapter.getItem(i);
            uuids.add(entry != null ? entry.uuid : null);
        }
        int at = resolveInventoryScrollPosition(saved.anchorUuid,
                uuids, saved.position);
        if (at >= 0) {
            this.itemListView.setSelectionFromTop(at,
                    saved.offsetPx);
        }
        if (this.scrollRestoreAwaitWorn) {
            // Build 9.58 (R6): multi wear/detach -- the
            // confirm apply restored once; stay armed for
            // the async worn-set delivery that actually
            // moves rows, then consume there. A delayed
            // disarm covers the no-delivery case so a
            // later scroll is never snapped back (R10).
            this.scrollRestoreAwaitWorn = false;
            final ListView list = this.itemListView;
            list.postDelayed(() -> {
                this.scrollRestorePending = false;
            }, 3000L);
            return;
        }
        this.scrollRestorePending = false;
    }

    private boolean isInventoryLoading() {
        Boolean folder = this.folderLoading.getData();
        if (folder != null && folder.booleanValue()) {
            return true;
        }
        Boolean search = this.searchRunning.getData();
        return search != null && search.booleanValue();
    }

    /** Build 9.58 (R6): capture the first-visible anchor
     * before a data apply swaps rows, restore it after,
     * so insertions above the viewport (streaming search
     * results, worn-filter membership changes, newest-
     * first arrivals) do not shift content under the
     * user. ListView alone preserves only the index. */
    private void captureAnchorForApply() {
        this.applyAnchorArmed = false;
        if (this.scrollRestorePending || isHidden()
                || this.itemListView == null
                || this.adapter == null
                || this.adapter.getCount() == 0) {
            return;
        }
        int position = this.itemListView
                .getFirstVisiblePosition();
        if (position <= 0) {
            return;
        }
        SLInventoryEntry anchor = this.adapter.getItem(position);
        if (anchor == null || anchor.uuid == null) {
            return;
        }
        View first = this.itemListView.getChildAt(0);
        this.applyAnchorUuid = anchor.uuid;
        this.applyAnchorOffsetPx = first != null
                ? first.getTop()
                        - this.itemListView.getPaddingTop()
                : 0;
        this.applyAnchorArmed = true;
    }

    private void restoreAnchorAfterApply() {
        if (!this.applyAnchorArmed) {
            return;
        }
        this.applyAnchorArmed = false;
        if (this.itemListView == null || this.adapter == null) {
            return;
        }
        for (int i = 0; i < this.adapter.getCount(); i++) {
            SLInventoryEntry entry = this.adapter.getItem(i);
            if (entry != null
                    && this.applyAnchorUuid.equals(entry.uuid)) {
                if (i != this.itemListView
                        .getFirstVisiblePosition()) {
                    this.itemListView.setSelectionFromTop(i,
                            this.applyAnchorOffsetPx);
                }
                return;
            }
        }
    }

    /** Capture, then mark the next data apply as a restore
     * point (wear/add in place, return from detail). */
    private void preserveScrollForReturn() {
        preserveScrollForReturn(false);
    }

    private void preserveScrollForReturn(boolean awaitWorn) {
        captureScroll();
        this.scrollRestorePending = true;
        this.scrollRestoreAwaitWorn = awaitWorn;
    }

    /** Build 9.58 (R10): cancelled/failed multi
     * wear/detach must not leave restore armed. */
    private void disarmScrollRestore() {
        this.scrollRestorePending = false;
        this.scrollRestoreAwaitWorn = false;
    }
    private final SubscriptionData<SubscriptionSingleKey, Boolean> searchRunning;
    private final SubscriptionData<SubscriptionSingleKey, ImmutableMap<UUID, String>> wornAttachments;
    private final SubscriptionData<SubscriptionSingleKey, Table<SLWearableType, UUID, SLWearable>> wornWearables;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final String SELECTED_INVENTORY_ENTRY = "selectedInventoryEntry";
    private static final int[] folderActionIds = {R.id.inventory_go_up_item, R.id.inventory_create_item, R.id.inventory_folder_create_item, R.id.inventory_folder_create_landmark, R.id.inventory_folder_create_notecard, R.id.inventory_folder_upload_picture, R.id.inventory_folder_delete_item, R.id.inventory_folder_rename_item, R.id.inventory_folder_share_item, R.id.inventory_folder_cut_item, R.id.inventory_folder_copy_item, R.id.inventory_folder_paste_item, R.id.inventory_folder_paste_as_link_item};

    /* JADX INFO: compiled from: InventoryFragment.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[InventoryActivity.SelectAction.values().length];
            try {
                iArr[InventoryActivity.SelectAction.applyFirstLife.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                iArr[InventoryActivity.SelectAction.applyUserProfile.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                iArr[InventoryActivity.SelectAction.applyPickImage.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    @JvmStatic
    public static final Bundle makeDetailsArguments(Bundle bundle) {
        return INSTANCE.makeDetailsArguments(bundle);
    }

    @JvmStatic
    public static Bundle makeSelection(UUID uuid, String str) {
        return INSTANCE.makeSelection(uuid, str);
    }

    @JvmStatic
    public static final Fragment newInstance(Bundle bundle, boolean z) {
        return INSTANCE.newInstance(bundle, z);
    }

    public InventoryFragment() {
        ImmutableMap<Integer, MenuItem> immutableMapOf = ImmutableMap.of();
        Intrinsics.checkNotNullExpressionValue(immutableMapOf, "of(...)");
        this.folderActionMenuItems = immutableMapOf;
        this.entryList = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda14
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                InventoryFragment.entryList$lambda$0(InventoryFragment.this, (InventoryEntryList) obj);
            }
        }, null, 4, null);
        this.clipboardEntry = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda15
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                InventoryFragment.clipboardEntry$lambda$1(InventoryFragment.this, (InventoryManager.InventoryClipboardEntry) obj);
            }
        }, null, 4, null);
        this.agentCircuit = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda16
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                InventoryFragment.agentCircuit$lambda$2(InventoryFragment.this, (SLAgentCircuit) obj);
            }
        }, null, 4, null);
        this.folderLoading = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda17
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                InventoryFragment.folderLoading$lambda$3(InventoryFragment.this, ((Boolean) obj).booleanValue());
            }
        }, null, 4, null);
        this.searchRunning = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda1
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                InventoryFragment.searchRunning$lambda$4(InventoryFragment.this, ((Boolean) obj).booleanValue());
            }
        }, null, 4, null);
        this.wornAttachments = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda2
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                InventoryFragment.wornAttachments$lambda$5(InventoryFragment.this, (ImmutableMap) obj);
            }
        }, null, 4, null);
        this.wornWearables = new SubscriptionData<>(UIThreadExecutor.INSTANCE.getInstance(), new Subscription.OnData() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda3
            @Override // com.lumiyaviewer.lumiya.react.Subscription.OnData
            public final void onData(Object obj) {
                InventoryFragment.wornWearables$lambda$6(InventoryFragment.this, (Table) obj);
            }
        }, null, 4, null);
        this.loadableMonitor = new LoadableMonitor(this.entryList);
        this.itemClickListener = new AdapterView.OnItemClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda4
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                InventoryFragment.itemClickListener$lambda$7(InventoryFragment.this, adapterView, view, i, j);
            }
        };
        this.saveAsClickListener = new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda5
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                InventoryFragment.saveAsClickListener$lambda$8(InventoryFragment.this, view);
            }
        };
    }

    /* JADX INFO: compiled from: InventoryFragment.kt */
    @Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0010\u0015\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\fH\u0007J\u001c\u0010\u000e\u001a\u00020\f2\b\u0010\u000f\u001a\u0004\u0018\u00010\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0004H\u0007J\u001a\u0010\u0012\u001a\u00020\u00132\b\u0010\r\u001a\u0004\u0018\u00010\f2\u0006\u0010\u0014\u001a\u00020\u0015H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFragment$Companion;", "", "()V", "FOLDER_ID_KEY", "", "IS_MASTER_FRAGMENT", "IS_SEARCHING_KEY", "SEARCH_STRING_KEY", "SELECTED_INVENTORY_ENTRY", "folderActionIds", "", "makeDetailsArguments", "Landroid/os/Bundle;", "bundle", "makeSelection", "uuid", "Ljava/util/UUID;", "str", "newInstance", "Landroidx/fragment/app/Fragment;", "z", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeDetailsArguments(Bundle bundle) {
            Intrinsics.checkNotNullParameter(bundle, "bundle");
            Bundle bundle2 = new Bundle();
            bundle2.putString(InventoryFragment.FOLDER_ID_KEY, bundle.getString(InventoryFragment.FOLDER_ID_KEY));
            bundle2.putString(InventoryFragment.SEARCH_STRING_KEY, bundle.getString(InventoryFragment.SEARCH_STRING_KEY));
            bundle2.putBoolean(InventoryFragment.IS_SEARCHING_KEY, bundle.getBoolean(InventoryFragment.IS_SEARCHING_KEY));
            return bundle2;
        }

        @JvmStatic
        public final Bundle makeSelection(UUID uuid, String str) {
            Bundle bundle = new Bundle();
            if (uuid != null) {
                bundle.putString(InventoryFragment.FOLDER_ID_KEY, uuid.toString());
            }
            bundle.putBoolean(InventoryFragment.IS_SEARCHING_KEY, str != null);
            bundle.putString(InventoryFragment.SEARCH_STRING_KEY, str);
            return bundle;
        }

        @JvmStatic
        public final Fragment newInstance(Bundle bundle, boolean z) {
            InventoryFragment inventoryFragment = new InventoryFragment();
            Bundle bundle2 = new Bundle();
            if (bundle != null) {
                bundle2.putAll(bundle);
            }
            bundle2.putBoolean(InventoryFragment.IS_MASTER_FRAGMENT, z);
            inventoryFragment.setArguments(bundle2);
            return inventoryFragment;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void entryList$lambda$0(InventoryFragment this$0, InventoryEntryList inventoryEntryList) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(inventoryEntryList, "inventoryEntryList");
        this$0.onInventoryEntryList(inventoryEntryList);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void clipboardEntry$lambda$1(InventoryFragment this$0, InventoryManager.InventoryClipboardEntry clipboardEntry) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(clipboardEntry, "clipboardEntry");
        this$0.onClipboardEntry(clipboardEntry);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void agentCircuit$lambda$2(InventoryFragment this$0, SLAgentCircuit sLAgentCircuit) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        this$0.onAgentCircuit(sLAgentCircuit);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void folderLoading$lambda$3(InventoryFragment this$0, boolean bool) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onLoadingStatusChanged(bool);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void searchRunning$lambda$4(InventoryFragment this$0, boolean bool) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.onLoadingStatusChanged(bool);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void wornAttachments$lambda$5(InventoryFragment this$0, ImmutableMap immutableMap) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(immutableMap, "immutableMap");
        this$0.onWornAttachmentsChanged(immutableMap);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void wornWearables$lambda$6(InventoryFragment this$0, Table table) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(table, "table");
        this$0.onWornWearablesChanged(table);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void itemClickListener$lambda$7(InventoryFragment this$0, AdapterView adapterView, View view, int i, long j) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(adapterView);
        Intrinsics.checkNotNull(view);
        this$0.onItemClicked(adapterView, view, i, j);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void saveAsClickListener$lambda$8(InventoryFragment this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNull(view);
        this$0.onSaveAsClicked(view);
    }

    private final void applyPickImage(SLInventoryEntry sLInventoryEntry, PickInfoReply pickInfoReply) {
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data == null || pickInfoReply == null) {
            return;
        }
        SLModules modules = data.getModules();
        Intrinsics.checkNotNull(modules);
        SLUserProfiles userProfiles = modules.getUserProfiles();
        UUID uuid = pickInfoReply.Data_Field.PickID;
        Intrinsics.checkNotNull(uuid);
        UUID uuid2 = pickInfoReply.Data_Field.CreatorID;
        Intrinsics.checkNotNull(uuid2);
        UUID uuid3 = pickInfoReply.Data_Field.ParcelID;
        Intrinsics.checkNotNull(uuid3);
        String strStringFromVariableOEM = SLMessage.INSTANCE.stringFromVariableOEM(pickInfoReply.Data_Field.Name);
        String strStringFromVariableUTF = SLMessage.INSTANCE.stringFromVariableUTF(pickInfoReply.Data_Field.Desc);
        UUID uuid4 = sLInventoryEntry.assetUUID;
        Intrinsics.checkNotNull(uuid4);
        LLVector3d lLVector3d = pickInfoReply.Data_Field.PosGlobal;
        Intrinsics.checkNotNull(lLVector3d);
        userProfiles.UpdatePickInfo(uuid, uuid2, uuid3, strStringFromVariableOEM, strStringFromVariableUTF, uuid4, lLVector3d, pickInfoReply.Data_Field.SortOrder, pickInfoReply.Data_Field.Enabled);
        FragmentActivity activity = getActivity();
        if (activity != null) {
            activity.finish();
        }
    }

    private final void applyProfilePic(SLInventoryEntry sLInventoryEntry, boolean z, AvatarPropertiesReply avatarPropertiesReply) {
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data != null && avatarPropertiesReply != null) {
            UUID uuid = avatarPropertiesReply.PropertiesData_Field.ImageID;
            UUID uuid2 = avatarPropertiesReply.PropertiesData_Field.FLImageID;
            if (z) {
                uuid2 = sLInventoryEntry.assetUUID;
            } else {
                uuid = sLInventoryEntry.assetUUID;
            }
            SLModules modules = data.getModules();
            Intrinsics.checkNotNull(modules);
            SLUserProfiles userProfiles = modules.getUserProfiles();
            Intrinsics.checkNotNull(uuid);
            Intrinsics.checkNotNull(uuid2);
            /* BUILD 9.63: PUT only the image id when the cap is
             * present; resending both texts via UDP would trim
             * a long About. */
            if (!userProfiles.PutAvatarProfileImage(z, z ? uuid2 : uuid)) {
                userProfiles.UpdateAvatarProperties(uuid, uuid2, SLMessage.INSTANCE.stringFromVariableUTF(avatarPropertiesReply.PropertiesData_Field.AboutText), SLMessage.INSTANCE.stringFromVariableUTF(avatarPropertiesReply.PropertiesData_Field.FLAboutText), (avatarPropertiesReply.PropertiesData_Field.Flags & 1) != 0, (avatarPropertiesReply.PropertiesData_Field.Flags & 2) != 0, SLMessage.INSTANCE.stringFromVariableOEM(avatarPropertiesReply.PropertiesData_Field.ProfileURL));
            }
        }
        FragmentActivity activity = getActivity();
        if (activity != null) {
            activity.finish();
        }
    }

    private final boolean folderActionsVisible() {
        if (isMasterFragment()) {
            return !isSplitScreen();
        }
        return true;
    }

    private final UUID forTransferToUUID() {
        Intent intent;
        String stringExtra;
        FragmentActivity activity = getActivity();
        if (activity == null || (intent = activity.getIntent()) == null || (stringExtra = intent.getStringExtra("transferToID")) == null) {
            return null;
        }
        return UUIDPool.INSTANCE.getUUID(stringExtra);
    }

    private final SLAssetType getFilterAssetType() {
        Intent intent;
        SLAssetType byType;
        FragmentActivity activity = getActivity();
        if (activity == null || (intent = activity.getIntent()) == null || (byType = SLAssetType.INSTANCE.getByType(intent.getIntExtra("selectActionAssetType", SLAssetType.AT_UNKNOWN.getTypeCode()))) == SLAssetType.AT_UNKNOWN) {
            return null;
        }
        return byType;
    }

    private final InventoryQuery getInventoryQuery() {
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        UUID uuid = UUIDPool.INSTANCE.getUUID(arguments.getString(FOLDER_ID_KEY));
        String string = arguments.getBoolean(IS_SEARCHING_KEY) ? arguments.getString(SEARCH_STRING_KEY) : null;
        if (string != null) {
            string = StringsKt.trim((CharSequence) string).toString();
        }
        String emptyToNull = Strings.emptyToNull(string);
        return InventoryQuery.INSTANCE.create(emptyToNull != null ? null : uuid, emptyToNull, isMasterFragment() || !isSplitScreen(), (isMasterFragment() && isSplitScreen()) ? false : true, InventoryFragmentHelper.INSTANCE.getSortOrder(requireContext()) == 0, getFilterAssetType());
    }

    private final InventoryActivity.SelectAction getSelectAction() {
        Intent intent;
        String stringExtra;
        FragmentActivity activity = getActivity();
        if (activity == null || (intent = activity.getIntent()) == null || (stringExtra = intent.getStringExtra("selectAction")) == null) {
            return null;
        }
        try {
            return InventoryActivity.SelectAction.valueOf(stringExtra);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private final UserManager getUserManager() {
        FragmentActivity activity = getActivity();
        if (activity != null) {
            return ActivityUtils.getUserManager(activity.getIntent());
        }
        return null;
    }

    private final boolean isForSelectItem() {
        Intent intent;
        FragmentActivity activity = getActivity();
        if (activity == null || (intent = activity.getIntent()) == null) {
            return false;
        }
        return intent.getBooleanExtra("forSelectItem", false);
    }

    private final boolean isMasterFragment() {
        Bundle arguments = getArguments();
        if (arguments == null || !arguments.containsKey(IS_MASTER_FRAGMENT)) {
            return false;
        }
        return arguments.getBoolean(IS_MASTER_FRAGMENT);
    }

    private final boolean isSplitScreen() {
        FragmentActivity activity = getActivity();
        if (activity instanceof MasterDetailsActivity) {
            return ((MasterDetailsActivity) activity).getIsSplitScreen();
        }
        return false;
    }


    // ---- Build 9.38 inventory overhaul Phase 1+2 ----

    /** Filter + multi-select are normal-browsing tools only: never
     * in select-item/transfer mode, save mode, or the split-screen
     * master (folders) pane. */
    private boolean inventoryToolsEnabled() {
        if (isForSelectItem() || isSaveMode()) {
            return false;
        }
        return !(isMasterFragment() && isSplitScreen());
    }

    private boolean isSaveMode() {
        if (this.saveInfo != null) {
            return true;
        }
        FragmentActivity activity = getActivity();
        return activity != null && activity.getIntent() != null
                && activity.getIntent().hasExtra("forSaveInfo");
    }

    private InventoryDB inventoryDatabase() {
        UserManager userManager = getUserManager();
        return userManager != null
                ? userManager.getInventoryManager().getDatabase() : null;
    }

    private SLInventoryEntry resolveLinkEntry(SLInventoryEntry entry,
            InventoryDB database) {
        if (entry == null || entry.assetType != 24 || database == null) {
            return null;
        }
        try {
            return database.resolveLink(entry);
        } catch (Exception e) {
            return null;
        }
    }

    private Function<SLInventoryEntry, SLInventoryEntry> linkResolver() {
        final InventoryDB database = inventoryDatabase();
        return entry -> resolveLinkEntry(entry, database);
    }

    private boolean isWornEntry(SLInventoryEntry entry) {
        return entry.whatIsItemWornOn(this.wornAttachments.getData(),
                this.wornWearables.getData(), false) != null;
    }

    private List<SLInventoryEntry> entriesOf(InventoryEntryList list) {
        List<SLInventoryEntry> entries = new ArrayList<>();
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                SLInventoryEntry entry = list.get(i);
                if (entry != null) {
                    entries.add(entry);
                }
            }
        }
        return entries;
    }

    private List<SLInventoryEntry> currentVisibleEntries() {
        return this.visibleEntries != null
                ? this.visibleEntries : entriesOf(this.lastEntryList);
    }

    private boolean isSearchingScope() {
        Bundle arguments = getArguments();
        return arguments != null
                && arguments.getBoolean(IS_SEARCHING_KEY)
                && arguments.getString(SEARCH_STRING_KEY) != null
                && !arguments.getString(SEARCH_STRING_KEY).trim().isEmpty();
    }

    private boolean newestFirstSort() {
        Context context = getContext();
        return context == null
                || InventoryFragmentHelper.INSTANCE
                        .getSortOrder(context) == 0;
    }

    /** Build 9.39: keep the all-inventory subscription alive
     * exactly while a filter is active. Build 9.40: also during
     * name search -- pruning needs the ancestor folders, which
     * the flat name-query results do not carry; the search text
     * composes as a name predicate over the global scope. */
    private void ensureGlobalFilterSubscription(boolean tools) {
        // Build 9.56: subscribe during search too, so the
        // first folder drill has the global scope ready.
        // Build 9.58 (R8): picker search drill needs the
        // global scope too; the split master does not.
        boolean want = (tools && (this.invFilter.isActive()
                || isSearchingScope()))
                || (isSearchingScope()
                        && !(isMasterFragment()
                                && isSplitScreen()));
        UserManager userManager = want ? getUserManager() : null;
        if (!want || userManager == null) {
            if (this.globalQuery != null) {
                this.globalEntryList.unsubscribe();
                this.filterSearchProcess.unsubscribe();
                this.globalQuery = null;
                this.lastGlobalEntryList = null;
            }
            return;
        }
        InventoryQuery query = InventoryQuery.INSTANCE.create(
                null, "", true, true, newestFirstSort(),
                (SLAssetType) null);
        if (!query.equals(this.globalQuery)) {
            this.globalQuery = query;
            this.lastGlobalEntryList = null;
            this.globalEntryList.subscribe(
                    userManager.getInventoryManager()
                            .getInventoryEntries(), query);
            this.filterSearchProcess.subscribe(
                    userManager.getInventoryManager().getSearchProcess(),
                    SubscriptionSingleKey.Value);
        }
    }

    private void onGlobalEntryList(InventoryEntryList list) {
        this.lastGlobalEntryList = list;
        if (this.invSelection.active
                || this.restoredSelectionUuids != null) {
            this.invSelection.rebind(entriesOf(list),
                    this.restoredSelectionUuids);
            // Build 9.58 (R3): global-scope delivery is
            // the point where unadopted restored UUIDs
            // are confirmed gone; only then drop the set.
            if (list != null && list.size() > 0
                    && restoredSelectionComplete(
                            this.restoredSelectionUuids,
                            this.invSelection, true)) {
                this.restoredSelectionUuids = null;
            }
            // Build 9.58 (R11): prune selection entries
            // confirmed deleted, once loading settled.
            if (this.invSelection.active && list != null
                    && list.size() > 0
                    && !isInventoryLoading()) {
                this.invSelection.pruneToGlobal(
                        entriesOf(list));
            }
        }
        applyFilterAndSelection();
        updateLoadingStatus();
    }

    private UUID currentFilteredFolder() {
        return this.filteredFolderStack.isEmpty() ? null
                : this.filteredFolderStack.get(
                        this.filteredFolderStack.size() - 1);
    }

    private String searchNameContains() {
        if (!isSearchingScope()) {
            return null;
        }
        Bundle arguments = getArguments();
        return arguments != null
                ? arguments.getString(SEARCH_STRING_KEY) : null;
    }

    /** Build 9.56 (Nessa: moving up from a folder reset
     * the search; it must not reset until cleared): search
     * and filter are independent predicates. An active
     * filter shows the pruned tree; search-only keeps its
     * flat results at the root and drills folders through
     * the same pruned stack, so Up pops one level with the
     * query, selection and per-level scroll intact. Only
     * explicitly clearing the search (or changing it)
     * resets the stack. */
    private boolean prunedNavActive() {
        // Build 9.58 (R8): search drill works in
        // select/save pickers too (it needs no filter or
        // selection UI); filter drill stays tools-only.
        return (inventoryToolsEnabled()
                        && this.invFilter.isActive())
                || (isSearchingScope()
                        && !this.filteredFolderStack.isEmpty());
    }

    /** Pop one drilled pruned level, preserving search,
     * filter, selection and the parent level's scroll.
     * False at the root: Up there must not fall through
     * to folder navigation that clears the search. */
    private boolean navigateUpPrunedFolder() {
        if (this.filteredFolderStack.isEmpty()) {
            return false;
        }
        captureScroll();
        this.filteredFolderStack.remove(
                this.filteredFolderStack.size() - 1);
        if (!this.filteredFolderNames.isEmpty()) {
            this.filteredFolderNames.remove(
                    this.filteredFolderNames.size() - 1);
        }
        this.scrollRestorePending = true;
        applyFilterAndSelection();
        updateLoadingStatus();
        return true;
    }

    /** Recompute the filtered view and both bars from current
     * filter/selection state. Unfiltered = raw query list, exactly
     * as before 9.38. Filtered (9.40) = one level of the pruned
     * tree over all inventory: folders containing matches plus
     * direct matches (9.39 listed every match flat, which Nessa
     * found very messy; Firestorm lists the folders). */
    private void applyFilterAndSelection() {
        if (this.adapter == null) {
            return;
        }
        captureAnchorForApply();
        boolean tools = inventoryToolsEnabled();
        ensureGlobalFilterSubscription(tools);
        if (!prunedNavActive()) {
            this.visibleEntries = null;
            this.filteredMatchCount = 0;
            this.adapter.setFilteredData(null);
            if (this.lastEntryList != null
                    && !isForSelectItem()) {
                setTitle(this.lastEntryList.getTitle(), null);
            }
        } else {
            InventoryFilterSelection.PrunedView view =
                    InventoryFilterSelection.prunedView(
                            this.invFilter,
                            entriesOf(this.lastGlobalEntryList),
                            linkResolver(),
                            entry -> isWornEntry(entry),
                            System.currentTimeMillis() / 1000L,
                            newestFirstSort(),
                            currentFilteredFolder(),
                            searchNameContains());
            this.visibleEntries = view.entries;
            this.filteredMatchCount = view.matchCount;
            this.adapter.setFilteredData(view.entries);
            if (!this.filteredFolderNames.isEmpty()) {
                setTitle(this.filteredFolderNames.get(
                        this.filteredFolderNames.size() - 1), null);
            } else if (this.lastEntryList != null
                    && !isForSelectItem()) {
                setTitle(this.lastEntryList.getTitle(), null);
            }
        }
        this.adapter.setSelection(new HashSet<>(this.invSelection.uuids()),
                tools && this.invSelection.active);
        updateInventoryBars(tools);
        // BUILD 9.42: refresh loading/empty state on every
        // apply, not only on callers that remembered to.
        // Apply-only paths (worn-set change under a worn
        // filter, search-scope change) could empty the view
        // while the empty message stayed null: a blank list
        // with no spinner and no message. Guarded:
        // updateLoadingStatus requires context + arguments.
        if (getContext() != null && getArguments() != null) {
            updateLoadingStatus();
        }
        updateFolderActionItems();
        restoreScrollIfPending();
        restoreAnchorAfterApply();
    }

    private void updateInventoryBars(boolean tools) {
        if (this.filterBar != null) {
            this.filterBar.setVisibility(tools ? View.VISIBLE : View.GONE);
            if (tools && this.filterSummary != null) {
                String text = this.invFilter.describe();
                if (!this.invFilter.isActive()
                        && isSearchingScope()) {
                    // Build 9.56: name the preserved search
                    // and drilled path instead of "All items".
                    text = "Search: " + searchNameContains();
                    if (!this.filteredFolderStack.isEmpty()) {
                        text += " (" + this.filteredMatchCount
                                + (this.filteredMatchCount == 1
                                        ? " match" : " matches")
                                + ")";
                    }
                    for (String name : this.filteredFolderNames) {
                        text += " / " + name;
                    }
                }
                if (this.invFilter.isActive()) {
                    text += " (" + this.filteredMatchCount
                            + (this.filteredMatchCount == 1
                                    ? " match" : " matches")
                            + (isSearchingScope() ? " in search"
                                    : " in all inventory")
                            + ")";
                    for (String name : this.filteredFolderNames) {
                        text += " / " + name;
                    }
                }
                this.filterSummary.setText(text);
            }
            if (this.filterClearButton != null) {
                this.filterClearButton.setVisibility(
                        this.invFilter.isActive() ? View.VISIBLE : View.GONE);
            }
            if (this.filterUpButton != null) {
                this.filterUpButton.setVisibility(
                        !this.filteredFolderStack.isEmpty()
                                ? View.VISIBLE : View.GONE);
            }
        }
        if (this.selectionBar != null) {
            boolean show = tools && this.invSelection.active;
            this.selectionBar.setVisibility(show ? View.VISIBLE : View.GONE);
            if (show && this.selectionSummary != null) {
                InventoryFilterSelection.WearPlan plan =
                        InventoryFilterSelection.buildWearPlan(
                                this.invSelection.entries(), linkResolver());
                this.selectionSummary.setText(this.invSelection.count()
                        + " selected (" + plan.entries.size() + " wearable)");
                if (this.wearSelectedButton != null) {
                    this.wearSelectedButton.setEnabled(!plan.entries.isEmpty());
                }
                if (this.addSelectedButton != null) {
                    this.addSelectedButton.setEnabled(!plan.entries.isEmpty());
                }
                if (this.detachSelectedButton != null) {
                    /* BUILD 9.201: RLV-locked worn items
                     * do not enable Detach. */
                    this.detachSelectedButton.setEnabled(
                            !detachableSelectedEntries9201()
                                    .isEmpty());
                }
                if (this.deleteSelectedButton != null) {
                    this.deleteSelectedButton.setEnabled(
                            this.invSelection.count() > 0);
                }
            }
        }
    }

    /** Explicit full reset (build 9.58: no longer fired
     * by folder navigation or predicate changes -- those
     * keep filter/selection, Firestorm parity). */
    private void clearFilterAndSelection() {
        this.invFilter.clear();
        this.filteredFolderStack.clear();
        this.filteredFolderNames.clear();
        this.invSelection.exit();
        this.restoredSelectionUuids = null;
        applyFilterAndSelection();
    }

    private int dp(int value) {
        Context context = getContext();
        float density = context != null
                ? context.getResources().getDisplayMetrics().density : 1.0f;
        return Math.round(value * density);
    }

    private Button barButton(Context context, String text,
            View.OnClickListener listener) {
        Button button = new Button(context);
        button.setText(text);
        button.setAllCaps(false);
        /* BUILD 9.181 tidy: default button minimum
         * width + padding made the filter/selection
         * rows wrap and overlap ("Wear exactly this"
         * over two lines, summary squeezed). Compact
         * single-line buttons, ellipsised, 13sp. */
        button.setSingleLine(true);
        button.setEllipsize(TextUtils.TruncateAt.END);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.0f);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(dp(40));
        button.setMinimumHeight(dp(40));
        button.setPadding(dp(8), 0, dp(8), 0);
        button.setOnClickListener(listener);
        return button;
    }

    private LinearLayout.LayoutParams barWeight() {
        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.0f);
        lp.leftMargin = dp(2);
        lp.rightMargin = dp(2);
        return lp;
    }

    private void buildInventoryBars(View root) {
        Context context = getContext();
        if (context == null || !(root instanceof LinearLayout)) {
            return;
        }
        LinearLayout layout = (LinearLayout) root;

        // BUILD 9.41 (Nessa 2026-12-14): the summary was
        // squeezed between the buttons and wrapped ugly. Two
        // rows now: buttons on top, summary full-width below
        // at 13sp, at most two lines ellipsized. Same handlers,
        // visibility and text as 9.40.
        LinearLayout filter = new LinearLayout(context);
        filter.setOrientation(LinearLayout.VERTICAL);
        filter.setPadding(dp(8), dp(2), dp(8), dp(2));
        LinearLayout filterRow = new LinearLayout(context);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        this.filterUpButton = barButton(context, "Up",
                v -> navigateUpPrunedFolder());
        this.filterUpButton.setVisibility(View.GONE);
        filterRow.addView(this.filterUpButton);
        filterRow.addView(barButton(context, "Filter",
                v -> showFilterDialog()));
        // BUILD 9.43 (inventory blank on 9.41/9.42, convicted
        // from diag log): spacer height must be exact 0, never
        // WRAP_CONTENT -- plain View.onMeasure uses
        // getDefaultSize, which returns the full AT_MOST spec
        // size, so a WRAP_CONTENT spacer expanded to the whole
        // screen height, the filter bar ate the screen and the
        // weighted list measured 0.
        filterRow.addView(new View(context),
                new LinearLayout.LayoutParams(0, 0, 1.0f));
        this.filterClearButton = barButton(context, "Clear", v -> {
            // Build 9.56: clearing the filter keeps any
            // active search; capture scroll first so the
            // view it lands on restores its own place.
            captureScroll();
            this.invFilter.clear();
            this.filteredFolderStack.clear();
            this.filteredFolderNames.clear();
            this.scrollRestorePending = true;
            applyFilterAndSelection();
            updateLoadingStatus();
        });
        filterRow.addView(this.filterClearButton);
        filter.addView(filterRow,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        this.filterSummary = new TextView(context);
        this.filterSummary.setPadding(dp(8), dp(2), dp(8), dp(2));
        this.filterSummary.setTextSize(
                TypedValue.COMPLEX_UNIT_SP, 13.0f);
        this.filterSummary.setMaxLines(2);
        this.filterSummary.setEllipsize(TextUtils.TruncateAt.END);
        filter.addView(this.filterSummary,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        this.filterBar = filter;
        // BUILD 9.42 hardening (inventory blank on 9.41, no
        // conviction -- see build9.42 notes): explicit
        // MATCH_PARENT x WRAP_CONTENT instead of relying on
        // generateDefaultLayoutParams for both bars.
        layout.addView(filter, 0,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout selection = new LinearLayout(context);
        selection.setOrientation(LinearLayout.VERTICAL);
        selection.setPadding(dp(8), dp(2), dp(8), dp(2));
        LinearLayout row1 = new LinearLayout(context);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        this.selectionSummary = new TextView(context);
        this.selectionSummary.setGravity(android.view.Gravity.CENTER_VERTICAL);
        this.selectionSummary.setSingleLine(true);
        this.selectionSummary.setEllipsize(
                TextUtils.TruncateAt.END);
        this.selectionSummary.setTextSize(
                TypedValue.COMPLEX_UNIT_SP, 13.0f);
        row1.addView(this.selectionSummary,
                new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
        row1.addView(barButton(context, "All", v -> {
            this.invSelection.selectAllVisible(currentVisibleEntries());
            applyFilterAndSelection();
        }));
        row1.addView(barButton(context, "Clear", v -> {
            this.invSelection.clear();
            applyFilterAndSelection();
        }));
        row1.addView(barButton(context, "Done", v -> {
            this.invSelection.exit();
            applyFilterAndSelection();
        }));
        selection.addView(row1);
        /* BUILD 9.181 tidy: two weighted buttons per
         * row (Wear|Add, then Detach|Delete) so no
         * label wraps or overlaps at phone width. */
        LinearLayout row2 = new LinearLayout(context);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        this.wearSelectedButton = barButton(context, "Wear exactly this",
                v -> confirmWearSelected(true));
        row2.addView(this.wearSelectedButton, barWeight());
        this.addSelectedButton = barButton(context, "Add to outfit",
                v -> confirmWearSelected(false));
        row2.addView(this.addSelectedButton, barWeight());
        selection.addView(row2);
        LinearLayout row3 = new LinearLayout(context);
        row3.setOrientation(LinearLayout.HORIZONTAL);
        // Build 9.55: detach the worn item(s) in the
        // selection, alongside Wear/Add.
        this.detachSelectedButton = barButton(context, "Detach",
                v -> confirmDetachSelected());
        row3.addView(this.detachSelectedButton, barWeight());
        /* BUILD 9.181: Delete the selection, to the
         * Trash folder, after confirmation. */
        this.deleteSelectedButton = barButton(context, "Delete",
                v -> confirmDeleteSelected9181());
        row3.addView(this.deleteSelectedButton, barWeight());
        selection.addView(row3);
        selection.setVisibility(View.GONE);
        this.selectionBar = selection;
        layout.addView(selection, 1,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private Spinner filterSpinner(Context context, String[] labels,
            int selected) {
        Spinner spinner = new Spinner(context);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(selected);
        return spinner;
    }

    private void showFilterDialog() {
        Context context = getContext();
        if (context == null || !inventoryToolsEnabled()) {
            return;
        }
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(20), dp(8), dp(20), dp(8));
        String[] titles = {"Type", "Worn", "Recent", "Links", "Sort"};
        Spinner[] spinners = {
            filterSpinner(context,
                    InventoryFilterSelection.CATEGORY_LABELS,
                    this.invFilter.category),
            filterSpinner(context,
                    InventoryFilterSelection.WORN_LABELS,
                    this.invFilter.worn),
            filterSpinner(context,
                    InventoryFilterSelection.RECENT_LABELS,
                    this.invFilter.recent),
            filterSpinner(context,
                    InventoryFilterSelection.LINKS_LABELS,
                    this.invFilter.links),
            filterSpinner(context,
                    new String[]{"Newest first", "Alphabetical"},
                    InventoryFragmentHelper.INSTANCE
                            .getSortOrder(context) == 0 ? 0 : 1)
        };
        for (int i = 0; i < titles.length; i++) {
            TextView label = new TextView(context);
            label.setText(titles[i]);
            body.addView(label);
            body.addView(spinners[i]);
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(body);
        new AlertDialog.Builder(context)
                .setTitle("Filter inventory")
                .setView(scroll)
                .setPositiveButton("Apply", (dialog, which) -> {
                    // Build 9.58 (R9/R5): capture scroll
                    // before mutating anything (the sort
                    // event re-queries synchronously), and
                    // only reset the drill stack when a
                    // filter field actually changed -- an
                    // unchanged or sort-only Apply keeps
                    // the drilled level. Selection is kept
                    // either way (Firestorm parity).
                    captureScroll();
                    boolean filterChanged =
                            this.invFilter.category
                                    != spinners[0]
                                            .getSelectedItemPosition()
                            || this.invFilter.worn
                                    != spinners[1]
                                            .getSelectedItemPosition()
                            || this.invFilter.recent
                                    != spinners[2]
                                            .getSelectedItemPosition()
                            || this.invFilter.links
                                    != spinners[3]
                                            .getSelectedItemPosition();
                    this.invFilter.category =
                            spinners[0].getSelectedItemPosition();
                    this.invFilter.worn =
                            spinners[1].getSelectedItemPosition();
                    this.invFilter.recent =
                            spinners[2].getSelectedItemPosition();
                    this.invFilter.links =
                            spinners[3].getSelectedItemPosition();
                    int sort = spinners[4].getSelectedItemPosition();
                    if (sort != InventoryFragmentHelper.INSTANCE
                            .getSortOrder(context)) {
                        InventoryFragmentHelper.INSTANCE
                                .setSortOrder$app_debug(context, sort);
                        EventBus.INSTANCE.getInstance().publish(
                                new InventorySortOrderChangedEvent(sort));
                    }
                    if (filterChanged) {
                        this.filteredFolderStack.clear();
                        this.filteredFolderNames.clear();
                    }
                    this.scrollRestorePending = true;
                    applyFilterAndSelection();
                    updateLoadingStatus();
                })
                .setNeutralButton("Clear filter", (dialog, which) -> {
                    captureScroll();
                    this.invFilter.clear();
                    this.filteredFolderStack.clear();
                    this.filteredFolderNames.clear();
                    this.scrollRestorePending = true;
                    applyFilterAndSelection();
                    updateLoadingStatus();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Wear exactly this (replaceAll) or Add to outfit, as one
     * ChangeOutfit call with the pre-built wear list. */
    private void confirmWearSelected(final boolean replaceAll) {
        preserveScrollForReturn(true);
        final InventoryFilterSelection.WearPlan plan =
                InventoryFilterSelection.buildWearPlan(
                        this.invSelection.entries(), linkResolver());
        if (plan.entries.isEmpty()) {
            disarmScrollRestore();
            Toast.makeText(getContext(),
                    "Nothing wearable selected", Toast.LENGTH_SHORT).show();
            return;
        }
        if (this.agentCircuit.getData() == null) {
            disarmScrollRestore();
            Toast.makeText(getContext(),
                    "Not connected", Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder message = new StringBuilder();
        if (replaceAll) {
            message.append("Wear exactly these ")
                    .append(plan.entries.size())
                    .append(" items? Everything else you are wearing"
                            + " (clothing layers and attachments)"
                            + " will be removed.");
        } else {
            message.append("Add these ").append(plan.entries.size())
                    .append(" items to your current outfit?");
        }
        if (plan.bodyParts > 0) {
            message.append("\n\n").append(plan.bodyParts)
                    .append(" body part(s) included: shape/skin/hair/eyes"
                            + " will be replaced.");
        }
        if (plan.entries.size() > 50) {
            message.append("\n\nThat is a lot of items to wear at once.");
        }
        if (plan.skipped > 0) {
            message.append("\n\n").append(plan.skipped)
                    .append(" selected item(s) cannot be worn"
                            + " and will be skipped.");
        }
        new AlertDialog.Builder(getContext())
                .setMessage(message.toString())
                .setPositiveButton(replaceAll ? "Wear" : "Add",
                        (dialog, which) -> {
                            SLAgentCircuit data =
                                    this.agentCircuit.getData();
                            if (data == null || data.getModules() == null) {
                                return;
                            }
                            SLAvatarAppearance appearance =
                                    data.getModules().getAvatarAppearance();
                            appearance.ChangeOutfit(plan.entries, replaceAll, null);
                            this.invSelection.exit();
                            applyFilterAndSelection();
                            Toast.makeText(getContext(),
                                    replaceAll ? "Wearing selected items"
                                            : "Added to outfit",
                                    Toast.LENGTH_SHORT).show();
                        })
                .setNegativeButton("Cancel",
                        (dialog, which) ->
                                disarmScrollRestore())
                .show();
    }

    /** Selected entries that are currently worn (links
     * resolved to their target, as in the wear plan). */
    private List<SLInventoryEntry> wornSelectedEntries() {
        List<SLInventoryEntry> worn = new ArrayList<>();
        for (SLInventoryEntry entry : this.invSelection.entries()) {
            SLInventoryEntry target = resolveLinkEntry(entry,
                    inventoryDatabase());
            SLInventoryEntry check = target != null ? target : entry;
            if (isWornEntry(check)) {
                worn.add(check);
            }
        }
        return worn;
    }

    /* BUILD 9.201: worn selection minus RLV-locked
     * items, using the same gate as single detach
     * and the 3D worn panel. Locked items are
     * excluded from the confirm count and are
     * never sent a detach. */
    private List<SLInventoryEntry>
            detachableSelectedEntries9201() {
        List<SLInventoryEntry> worn = wornSelectedEntries();
        SLAgentCircuit data = this.agentCircuit.getData();
        if (data == null || data.getModules() == null) {
            return worn;
        }
        SLAvatarAppearance appearance =
                data.getModules().getAvatarAppearance();
        List<SLInventoryEntry> detachable =
                new ArrayList<>();
        for (SLInventoryEntry entry : worn) {
            if (appearance.canDetachItem(entry)) {
                detachable.add(entry);
            }
        }
        return detachable;
    }

    /** Build 9.55: detach every worn item in the
     * multi-selection, one DetachInventoryItem each
     * (the same path single-item detach uses). */
    private void confirmDetachSelected() {
        preserveScrollForReturn(true);
        final List<SLInventoryEntry> worn =
                detachableSelectedEntries9201();
        if (worn.isEmpty()) {
            disarmScrollRestore();
            Toast.makeText(getContext(),
                    "No detachable worn items selected",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (this.agentCircuit.getData() == null) {
            disarmScrollRestore();
            Toast.makeText(getContext(),
                    "Not connected", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(getContext())
                .setMessage("Detach these " + worn.size()
                        + " worn item(s)?")
                .setPositiveButton("Detach",
                        (dialog, which) -> {
                            SLAgentCircuit data =
                                    this.agentCircuit.getData();
                            if (data == null || data.getModules() == null) {
                                return;
                            }
                            SLAvatarAppearance appearance =
                                    data.getModules().getAvatarAppearance();
                            for (SLInventoryEntry entry : worn) {
                                appearance.DetachInventoryItem(entry);
                            }
                            this.invSelection.exit();
                            applyFilterAndSelection();
                            Toast.makeText(getContext(),
                                    "Detaching " + worn.size()
                                            + " item(s)",
                                    Toast.LENGTH_SHORT).show();
                        })
                .setNegativeButton("Cancel",
                        (dialog, which) ->
                                disarmScrollRestore())
                .show();
    }

    /* BUILD 9.181: Delete every selected item after
     * one confirmation. Classification mirrors the
     * existing single-item delete
     * (InventoryFragmentHelper.DeleteInventoryEntry):
     * trashable non-links move to the Trash folder
     * (TrashInventoryItem -> MoveInventoryItem to
     * special folder 14, reliable, folder refresh on
     * ack); links delete only the link and items
     * already in Trash delete permanently
     * (RemoveInventoryItem). The dialog says which
     * counts go where, and warns about worn items.
     * Cancel sends nothing. */
    private void confirmDeleteSelected9181() {
        preserveScrollForReturn(true);
        final List<SLInventoryEntry> selected =
                new ArrayList<>(this.invSelection.entries());
        if (selected.isEmpty()) {
            disarmScrollRestore();
            Toast.makeText(getContext(),
                    "Nothing selected", Toast.LENGTH_SHORT).show();
            return;
        }
        SLAgentCircuit circuit = this.agentCircuit.getData();
        if (circuit == null || circuit.getModules() == null
                || circuit.getModules().getInventory() == null) {
            disarmScrollRestore();
            Toast.makeText(getContext(),
                    "Not connected", Toast.LENGTH_SHORT).show();
            return;
        }
        final SLInventory inventory =
                circuit.getModules().getInventory();
        int trash = 0;
        int permanent = 0;
        int worn = 0;
        for (SLInventoryEntry entry : selected) {
            if (com.lumiyaviewer.lumiya.render.Perf9181
                    .classifyDelete9181(
                            inventory.canMoveToTrash(entry),
                            entry.isLink())
                    == com.lumiyaviewer.lumiya.render.Perf9181
                            .DELETE_TRASH9181) {
                trash++;
            } else {
                permanent++;
            }
            SLInventoryEntry target = resolveLinkEntry(entry,
                    inventoryDatabase());
            if (isWornEntry(target != null ? target : entry)) {
                worn++;
            }
        }
        StringBuilder message = new StringBuilder();
        message.append("Delete these ").append(selected.size())
                .append(" selected item(s)?");
        if (trash > 0) {
            message.append("\n\n").append(trash)
                    .append(" item(s) will move to your Trash folder.");
        }
        if (permanent > 0) {
            message.append("\n\n").append(permanent)
                    .append(" item(s) are links or already in Trash"
                            + " and will be deleted permanently"
                            + " (a link deletes only the link).");
        }
        if (worn > 0) {
            message.append("\n\n").append(worn)
                    .append(" selected item(s) are currently worn.");
        }
        new AlertDialog.Builder(getContext())
                .setMessage(message.toString())
                .setPositiveButton("Delete",
                        (dialog, which) -> {
                            SLAgentCircuit data =
                                    this.agentCircuit.getData();
                            if (data == null
                                    || data.getModules() == null
                                    || data.getModules()
                                            .getInventory() == null) {
                                return;
                            }
                            SLInventory inv = data.getModules()
                                    .getInventory();
                            for (SLInventoryEntry entry : selected) {
                                if (com.lumiyaviewer.lumiya.render
                                        .Perf9181.classifyDelete9181(
                                                inv.canMoveToTrash(entry),
                                                entry.isLink())
                                        == com.lumiyaviewer.lumiya
                                                .render.Perf9181
                                                .DELETE_TRASH9181) {
                                    inv.TrashInventoryItem(entry);
                                    com.lumiyaviewer.lumiya.render
                                            .Perf9181.trash9181++;
                                } else {
                                    inv.DeleteInventoryItem(entry);
                                    com.lumiyaviewer.lumiya.render
                                            .Perf9181.permanent9181++;
                                }
                            }
                            this.invSelection.exit();
                            applyFilterAndSelection();
                            Toast.makeText(getContext(),
                                    "Deleting " + selected.size()
                                            + " item(s)",
                                    Toast.LENGTH_SHORT).show();
                        })
                .setNegativeButton("Cancel",
                        (dialog, which) ->
                                disarmScrollRestore())
                .show();
    }

    private boolean onItemLongClicked(int position) {
        if (!inventoryToolsEnabled() || this.adapter == null) {
            return false;
        }
        SLInventoryEntry item = this.adapter.getItem(position);
        if (item == null) {
            return false;
        }
        /* BUILD 9.183: long-touch a folder offers
         * Open / Delete (Delete confirms first, then
         * Trash or permanent inside Trash; system
         * folders refused with a message). Items keep
         * the 9.181 multi-select entry unchanged. */
        if (InventoryFilterSelection.isFolderEntry(item)) {
            showFolderMenu9183(item);
            return true;
        }
        this.invSelection.enter(item);
        applyFilterAndSelection();
        return true;
    }

    /* BUILD 9.183: folder long-touch menu. */
    private void showFolderMenu9183(
            final SLInventoryEntry folder) {
        if (getContext() == null || folder == null) {
            return;
        }
        new AlertDialog.Builder(getContext())
                .setTitle(folder.name)
                .setItems(new String[]{"Open", "Delete"},
                        (dialog, which) -> {
                            if (which == 0) {
                                if (folder.uuid != null) {
                                    navigateToFolder(folder.uuid);
                                }
                            } else {
                                confirmDeleteFolder9183(folder);
                            }
                        })
                .show();
    }

    /* BUILD 9.183: is this folder inside Trash (any
     * ancestor is the Trash folder)? Walks the local
     * DB parent chain, capped; fail-open false. */
    private boolean folderInTrash9183(
            SLInventoryEntry folder, SLInventory inventory) {
        try {
            UUID trash = inventory.findSpecialFolder(14);
            if (trash == null) {
                return false;
            }
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    inventoryDatabase();
            UUID parent = folder.parentUUID;
            for (int depth = 0; depth < 32 && parent != null;
                    depth++) {
                if (trash.equals(parent)) {
                    return true;
                }
                if (db == null) {
                    return false;
                }
                SLInventoryEntry up = db.findEntry(parent);
                if (up == null) {
                    return false;
                }
                parent = up.parentUUID;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /* BUILD 9.183: descendant count from the local
     * cache (recursive), -1 when unavailable so the
     * confirmation simply omits it. The cache may
     * not hold unfetched contents; wording says
     * "known" only via the count line itself. */
    private int folderContents9183(SLInventoryEntry folder) {
        try {
            com.lumiyaviewer.lumiya.orm.InventoryDB db =
                    inventoryDatabase();
            if (db == null || folder.get_id() == 0) {
                return -1;
            }
            android.database.Cursor cursor = db.getDb().rawQuery(
                    "WITH RECURSIVE sub(id) AS ("
                    + "SELECT _id FROM Entries"
                    + " WHERE parent_id = ?"
                    + " UNION ALL SELECT e._id FROM Entries e"
                    + " JOIN sub ON e.parent_id = sub.id)"
                    + " SELECT COUNT(*) FROM sub",
                    new String[]{String.valueOf(folder.get_id())});
            try {
                if (cursor.moveToFirst()) {
                    return cursor.getInt(0);
                }
            } finally {
                cursor.close();
            }
        } catch (Exception ignored) {
        }
        return -1;
    }

    /* BUILD 9.183: Delete a folder after confirmation.
     * User folder -> Trash (TrashInventoryItem ->
     * MoveInventoryItem folder branch reparents via
     * UpdateInventoryFolder, reliable, refresh on
     * ack, same path 9.181 item Delete uses). User
     * folder already in Trash -> permanent
     * (DeleteInventoryItem folder branch,
     * RemoveInventoryFolder). System/preferred
     * folder -> clear refusal, nothing sent.
     * Cancel sends nothing. */
    private void confirmDeleteFolder9183(
            final SLInventoryEntry folder) {
        preserveScrollForReturn(true);
        SLAgentCircuit circuit = this.agentCircuit.getData();
        if (circuit == null || circuit.getModules() == null
                || circuit.getModules().getInventory() == null) {
            disarmScrollRestore();
            Toast.makeText(getContext(),
                    "Not connected", Toast.LENGTH_SHORT).show();
            return;
        }
        final SLInventory inventory =
                circuit.getModules().getInventory();
        final int kind = com.lumiyaviewer.lumiya.render
                .Perf9183.classifyFolderDelete9183(
                        folder.typeDefault,
                        folderInTrash9183(folder, inventory));
        if (kind == com.lumiyaviewer.lumiya.render.Perf9183
                .FOLDER_PROTECTED9183) {
            disarmScrollRestore();
            com.lumiyaviewer.lumiya.render.Perf9183
                    .folderProtected9183++;
            new AlertDialog.Builder(getContext())
                    .setTitle(folder.name)
                    .setMessage("This is a system folder"
                            + " and can't be deleted.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }
        int contents = folderContents9183(folder);
        StringBuilder message = new StringBuilder();
        message.append("Delete the folder \"")
                .append(folder.name).append("\"?");
        if (contents > 0) {
            message.append("\n\nIt contains ")
                    .append(contents)
                    .append(" known item(s), including"
                            + " subfolders.");
        } else if (contents == 0) {
            message.append("\n\nIt is empty.");
        }
        if (kind == com.lumiyaviewer.lumiya.render.Perf9183
                .FOLDER_PERMANENT9183) {
            message.append("\n\nIt is already in Trash,"
                    + " so it and everything inside will"
                    + " be deleted permanently.");
        } else {
            message.append("\n\nIt and everything inside"
                    + " will move to your Trash folder.");
        }
        new AlertDialog.Builder(getContext())
                .setMessage(message.toString())
                .setPositiveButton("Delete",
                        (dialog, which) -> {
                            SLAgentCircuit data =
                                    this.agentCircuit.getData();
                            if (data == null
                                    || data.getModules() == null
                                    || data.getModules()
                                            .getInventory() == null) {
                                return;
                            }
                            SLInventory inv = data.getModules()
                                    .getInventory();
                            if (kind == com.lumiyaviewer.lumiya
                                    .render.Perf9183
                                    .FOLDER_PERMANENT9183) {
                                inv.DeleteInventoryItem(folder);
                                com.lumiyaviewer.lumiya.render
                                        .Perf9183
                                        .folderPermanent9183++;
                                Toast.makeText(getContext(),
                                        "Deleting folder "
                                                + folder.name,
                                        Toast.LENGTH_SHORT).show();
                            } else {
                                inv.TrashInventoryItem(folder);
                                com.lumiyaviewer.lumiya.render
                                        .Perf9183
                                        .folderTrash9183++;
                                Toast.makeText(getContext(),
                                        "Moving folder "
                                                + folder.name
                                                + " to Trash",
                                        Toast.LENGTH_SHORT).show();
                            }
                            applyFilterAndSelection();
                        })
                .setNegativeButton("Cancel",
                        (dialog, which) -> {
                            com.lumiyaviewer.lumiya.render
                                    .Perf9183.folderCancel9183++;
                            disarmScrollRestore();
                        })
                .show();
    }

    private final void navigateToFolder(UUID uuid) {
        captureScroll();
        // Build 9.58 (R5, Firestorm parity): folder
        // navigation, search, filter and selection are
        // independent predicates. Opening a folder never
        // clears the others -- the old code wiped filter
        // + selection (and collapsed search outside split
        // master) on every plain navigation, including
        // split-master taps and delete-current-folder.
        // While a filter/search is active the pruned view
        // keeps showing; clearing the predicate lands in
        // the navigated folder at its saved scroll.
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        arguments.putString(FOLDER_ID_KEY, uuid.toString());
        this.scrollRestorePending = true;
        showInventoryList(getInventoryQuery());
    }

    public final void onAgentCircuit(SLAgentCircuit sLAgentCircuit) {
        Intrinsics.checkNotNullParameter(sLAgentCircuit, "sLAgentCircuit");
        updateFolderActionItems();
    }

    public final void onClipboardEntry(InventoryManager.InventoryClipboardEntry inventoryClipboardEntry) {
        Intrinsics.checkNotNullParameter(inventoryClipboardEntry, "inventoryClipboardEntry");
        updateFolderActionItems();
    }

    public final void onInventoryEntryList(InventoryEntryList inventoryEntryList) {
        Intrinsics.checkNotNullParameter(inventoryEntryList, "inventoryEntryList");
        Debug.Printf("InventoryFragment (%s): onInventoryEntryList: %d entries", this, Integer.valueOf(inventoryEntryList.size()));
        if (isForSelectItem()) {
            InventoryActivity.SelectAction selectAction = getSelectAction();
            if (selectAction != null) {
                setTitle(inventoryEntryList.getTitle(), getString(selectAction.getSubtitleResourceId()));
            } else {
                setTitle(inventoryEntryList.getTitle(), getString(forTransferToUUID() != null ? R.string.select_item_to_share_title : R.string.select_item_for_attachment_title));
            }
        } else {
            setTitle(inventoryEntryList.getTitle(), null);
        }
        this.lastEntryList = inventoryEntryList;
        if (this.invSelection.active || this.restoredSelectionUuids != null) {
            this.invSelection.rebind(entriesOf(inventoryEntryList),
                    this.restoredSelectionUuids);
            // Build 9.58 (R3): never drop the restored set
            // on this list while a filter/search scope is
            // active -- selected items outside this folder
            // arrive with the global list. Drop it only
            // when every UUID was adopted, or in plain
            // folder scope where this list is authoritative.
            boolean scoped = this.invFilter.isActive()
                    || isSearchingScope();
            if (restoredSelectionComplete(
                    this.restoredSelectionUuids,
                    this.invSelection, false)
                    || (!scoped
                            && inventoryEntryList.size() > 0)) {
                this.restoredSelectionUuids = null;
            }
        }
        if (this.adapter != null) {
            InventoryFolderAdapter inventoryFolderAdapter = this.adapter;
            Intrinsics.checkNotNull(inventoryFolderAdapter);
            inventoryFolderAdapter.setData(inventoryEntryList);
            applyFilterAndSelection();
        }
        updateLoadingStatus();
        updateFolderActionItems();
    }

    public final void onLoadingStatusChanged(boolean bool) {
        updateLoadingStatus();
    }

    public final void onWornAttachmentsChanged(ImmutableMap<UUID, String> immutableMap) {
        Intrinsics.checkNotNullParameter(immutableMap, "immutableMap");
        if (this.adapter != null) {
            InventoryFolderAdapter inventoryFolderAdapter = this.adapter;
            Intrinsics.checkNotNull(inventoryFolderAdapter);
            inventoryFolderAdapter.setWornAttachments(immutableMap);
            if (this.invFilter.worn != InventoryFilterSelection.WORN_ANY) {
                applyFilterAndSelection();
            }
        }
    }

    public final void onWornWearablesChanged(Table<SLWearableType, UUID, SLWearable> table) {
        Intrinsics.checkNotNullParameter(table, "table");
        if (this.adapter != null) {
            InventoryFolderAdapter inventoryFolderAdapter = this.adapter;
            Intrinsics.checkNotNull(inventoryFolderAdapter);
            inventoryFolderAdapter.setWornWearables(table);
            if (this.invFilter.worn != InventoryFilterSelection.WORN_ANY) {
                applyFilterAndSelection();
            }
        }
    }

    private final void performSelectAction(SLInventoryEntry sLInventoryEntry, InventoryActivity.SelectAction selectAction) {
        Intent intent;
        Bundle bundle = null;
        FragmentActivity activity = getActivity();
        if (activity != null && (intent = activity.getIntent()) != null) {
            bundle = intent.getBundleExtra("selectActionParams");
            Debug.Printf("InventoryAction: actionParams %s, has params %b", bundle, Boolean.valueOf(intent.hasExtra("selectActionParams")));
        }
        Bundle params = bundle == null ? new Bundle() : bundle;
        switch (WhenMappings.$EnumSwitchMapping$0[selectAction.ordinal()]) {
            case 1:
            case 2:
                applyProfilePic(sLInventoryEntry, selectAction == InventoryActivity.SelectAction.applyFirstLife, (AvatarPropertiesReply) params.getParcelable("oldProfileData"));
                break;
            case 3:
                applyPickImage(sLInventoryEntry, (PickInfoReply) params.getParcelable("oldPickData"));
                break;
        }
    }

    private final void selectPictureForUpload() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction("android.intent.action.GET_CONTENT");
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), 10);
    }

    private final void shareItem(final SLInventoryEntry sLInventoryEntry, final UUID uuid) {
        Intent intent;
        String str = null;
        if ((sLInventoryEntry.baseMask & sLInventoryEntry.ownerMask & 8192) == 0) {
            new AlertDialog.Builder(getContext()).setMessage(getString(R.string.item_is_no_transfer)).setCancelable(true).setNegativeButton("Dismiss", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda6
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    dialogInterface.cancel();
                }
            }).create().show();
            return;
        }
        final FragmentActivity activity = getActivity();
        if (activity != null && (intent = activity.getIntent()) != null) {
            str = intent.getStringExtra("transferToName");
        }
        Object[] objArr = {sLInventoryEntry.name, str == null ? getString(R.string.name_loading_title) : str};
        String string = getString(R.string.share_inv_item_title, Arrays.copyOf(objArr, objArr.length));
        Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
        if ((sLInventoryEntry.baseMask & sLInventoryEntry.ownerMask & 32768) == 0) {
            string = string + '\n' + getString(R.string.no_copy_item_transfer_confirm);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage(string).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                InventoryFragment.shareItem$lambda$10(InventoryFragment.this, uuid, sLInventoryEntry, activity, dialogInterface, i);
            }
        }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda8
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void shareItem$lambda$10(InventoryFragment this$0, UUID uuid, SLInventoryEntry sLInventoryEntry, FragmentActivity $activity, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(uuid, "$uuid");
        Intrinsics.checkNotNullParameter(sLInventoryEntry, "$sLInventoryEntry");
        dialogInterface.dismiss();
        SLAgentCircuit data = this$0.agentCircuit.getData();
        if (data != null) {
            data.OfferInventoryItem(uuid, sLInventoryEntry);
            if ($activity != null) {
                $activity.finish();
            }
        }
    }

    private final void showInventoryList(InventoryQuery inventoryQuery) {
        Debug.Printf("InventoryFragment (%s): showInventoryList '%s'", this, inventoryQuery);
        this.entryList.unsubscribe();
        this.agentCircuit.unsubscribe();
        this.clipboardEntry.unsubscribe();
        this.folderLoading.unsubscribe();
        UserManager userManager = getUserManager();
        if (inventoryQuery == null || userManager == null) {
            this.searchRunning.unsubscribe();
            this.wornAttachments.unsubscribe();
            this.wornWearables.unsubscribe();
            this.globalEntryList.unsubscribe();
            this.filterSearchProcess.unsubscribe();
            this.globalQuery = null;
            this.lastGlobalEntryList = null;
            InventoryFolderAdapter inventoryFolderAdapter = this.adapter;
            if (inventoryFolderAdapter != null) {
                inventoryFolderAdapter.setDatabase(null);
            }
        } else {
            this.wornAttachments.subscribe(userManager.getWornAttachmentsPool(), SubscriptionSingleKey.Value);
            this.wornWearables.subscribe(userManager.getWornWearablesPool(), SubscriptionSingleKey.Value);
            this.agentCircuit.subscribe(UserManager.INSTANCE.agentCircuits(), userManager.getUserID());
            UUID folderId = inventoryQuery.getFolderId();
            if (folderId != null) {
                this.folderLoading.subscribe(userManager.getInventoryManager().getFolderLoading(), folderId);
            }
            this.searchRunning.subscribe(userManager.getInventoryManager().getSearchRunning(), SubscriptionSingleKey.Value);
            this.clipboardEntry.subscribe(userManager.getInventoryManager().getClipboard(), SubscriptionSingleKey.Value);
            this.entryList.subscribe(userManager.getInventoryManager().getInventoryEntries(), inventoryQuery);
            if (isMasterFragment() && isSplitScreen()) {
                FragmentActivity activity = getActivity();
                if (activity instanceof MasterDetailsActivity) {
                    Companion companion = INSTANCE;
                    Bundle arguments = getArguments();
                    Intrinsics.checkNotNull(arguments);
                    ((MasterDetailsActivity) activity).setCurrentDetailsArguments(InventoryFragment.class, companion.makeDetailsArguments(arguments));
                }
            }
            if (this.adapter != null) {
                InventoryFolderAdapter inventoryFolderAdapter2 = this.adapter;
                Intrinsics.checkNotNull(inventoryFolderAdapter2);
                inventoryFolderAdapter2.setDatabase(userManager.getInventoryManager().getDatabase());
            }
        }
        updateLoadingStatus();
    }

    private final void updateFolderActionItems() {
        boolean isCopyable;
        boolean z;
        boolean z2;
        boolean z3;
        boolean z4;
        if (this.folderActionMenuItems.isEmpty()) {
            return;
        }
        // Build 9.56: while drilled into the pruned tree
        // (filter or search) the query folder field is the
        // underlying folder/search, not this level: show
        // only Up, which pops the stack.
        if (!this.filteredFolderStack.isEmpty()
                && (inventoryToolsEnabled()
                        || isSearchingScope())) {
            for (Map.Entry<Integer, MenuItem> entry
                    : this.folderActionMenuItems.entrySet()) {
                entry.getValue().setVisible(
                        entry.getKey() != null
                                && entry.getKey().intValue()
                                        == R.id.inventory_go_up_item);
            }
            return;
        }
        InventoryEntryList data = this.entryList.getData();
        SLInventoryEntry folder = data != null ? data.getFolderField() : null;
        if (!folderActionsVisible() || folder == null) {
            UnmodifiableIterator it = ((ImmutableCollection) this.folderActionMenuItems.values()).iterator();
            Intrinsics.checkNotNullExpressionValue(it, "iterator(...)");
            while (it.hasNext()) {
                ((MenuItem) it.next()).setVisible(false);
            }
            return;
        }
        InventoryManager.InventoryClipboardEntry data2 = this.clipboardEntry.getData();
        boolean hasData = this.agentCircuit.hasData();
        boolean equal = folder.parentUUID != null ? Objects.equal(folder.parentUUID, UUIDPool.ZeroUUID) : true;
        boolean z5 = folder.typeDefault >= 0;
        if (data2 != null) {
            isCopyable = !data2.isCut ? data2.inventoryEntry.isCopyable() : true;
        } else {
            isCopyable = false;
        }
        boolean z6 = data2 != null;
        UnmodifiableIterator it2 = ((ImmutableSet) this.folderActionMenuItems.entrySet()).iterator();
        while (it2.hasNext()) {
            Map.Entry entry = (Map.Entry) it2.next();
            Integer num = (Integer) entry.getKey();
            if (num != null && num.intValue() == R.id.inventory_go_up_item) {
                ((MenuItem) entry.getValue()).setVisible(!equal);
            } else {
                if (num != null && num.intValue() == R.id.inventory_create_item) {
                    z = true;
                } else {
                    z = num != null && num.intValue() == R.id.inventory_folder_create_item;
                }
                if (z) {
                    z2 = true;
                } else {
                    z2 = num != null && num.intValue() == R.id.inventory_folder_create_landmark;
                }
                if (z2) {
                    z3 = true;
                } else {
                    z3 = num != null && num.intValue() == R.id.inventory_folder_create_notecard;
                }
                if (z3) {
                    z4 = true;
                } else {
                    z4 = num != null && num.intValue() == R.id.inventory_folder_upload_picture;
                }
                if (z4) {
                    ((MenuItem) entry.getValue()).setVisible(hasData);
                } else if (num != null && num.intValue() == R.id.inventory_folder_paste_item) {
                    ((MenuItem) entry.getValue()).setVisible(isCopyable ? hasData : false);
                } else if (num != null && num.intValue() == R.id.inventory_folder_paste_as_link_item) {
                    ((MenuItem) entry.getValue()).setVisible(z6 ? hasData : false);
                } else {
                    ((MenuItem) entry.getValue()).setVisible((equal || !(z5 ^ true)) ? false : hasData);
                }
            }
        }
    }

    private final void updateLoadingStatus() {
        boolean z2;
        String string;
        Context ctx = getContext();
        if (ctx != null) {
            Bundle arguments = getArguments();
            Intrinsics.checkNotNull(arguments);
            boolean z3 = arguments.getBoolean(IS_SEARCHING_KEY);
            boolean z = false;
            if (this.folderLoading.isSubscribed()) {
                Boolean data = this.folderLoading.getData();
                z = data != null ? data.booleanValue() : false;
            }
            if (z3) {
                Boolean data2 = this.searchRunning.getData();
                z2 = (data2 != null ? data2.booleanValue() : false) | z;
            } else {
                z2 = z;
            }
            InventoryFolderAdapter inventoryFolderAdapter = this.adapter;
            boolean isEmpty = inventoryFolderAdapter != null ? inventoryFolderAdapter.isEmpty() : true;
            boolean globalPending = prunedNavActive()
                    && this.lastGlobalEntryList == null;
            this.loadableMonitor.setExtraLoading(
                    isEmpty ? (z2 || globalPending) : false);
            this.loadableMonitor.setButteryProgressBar(isEmpty ? false : z2);
            LoadableMonitor loadableMonitor = this.loadableMonitor;
            if (prunedNavActive() && isSearchingScope()
                    && !this.invFilter.isActive()) {
                string = "No items match the search here";
            } else if (this.invFilter.isActive() && inventoryToolsEnabled()) {
                string = "No items match the filter";
            } else if (z3) {
                if (isSplitScreen()) {
                    string = ctx.getString(isMasterFragment() ? R.string.no_inventory_folders_found : R.string.no_inventory_items_found);
                } else {
                    string = ctx.getString(R.string.no_inventory_entries_found);
                }
            } else if (isSplitScreen()) {
                string = ctx.getString(isMasterFragment() ? R.string.no_inventory_subfolders : R.string.no_inventory_subitems);
            } else {
                string = ctx.getString(R.string.no_inventory_subentries);
            }
            loadableMonitor.setEmptyMessage(isEmpty, string);
        }
    }

    private final void uploadImage(String str, Bitmap bitmap, UUID uuid, UUID uuid2) {
        String strNullToEmpty = Strings.nullToEmpty(str);
        Intrinsics.checkNotNullExpressionValue(strNullToEmpty, "nullToEmpty(...)");
        String trim = StringsKt.trim((CharSequence) strNullToEmpty).toString();
        int indexOf = KtTextDefaults.indexOf$default((CharSequence) trim, '.', 0, false, 6, (Object) null);
        if (indexOf != -1) {
            String strSubstring = trim.substring(0, indexOf);
            Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
            trim = StringsKt.trim((CharSequence) strSubstring).toString();
        }
        StringBuilder sb = new StringBuilder();
        boolean z = false;
        int length = trim.length();
        for (int i = 0; i < length; i++) {
            char charAt = trim.charAt(i);
            if (KtTextDefaults.indexOf$default((CharSequence) "0123456789ABCDEFGHIJKLMNOPQRSTUWXYZabcdefghijklmnopqrstuwxyz ", charAt, 0, false, 6, (Object) null) != -1) {
                sb.append(charAt);
                z = false;
            } else {
                if (!z) {
                    sb.append('_');
                }
                z = true;
            }
        }
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        String trim2 = StringsKt.trim((CharSequence) string).toString();
        if (Intrinsics.areEqual(trim2, "") || Intrinsics.areEqual(trim2, "_")) {
            trim2 = "Picture";
        }
        Debug.Printf("Upload: uploading name '%s' bitmap %d x %d", trim2, Integer.valueOf(bitmap.getWidth()), Integer.valueOf(bitmap.getHeight()));
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        Intrinsics.checkNotNull(uuid);
        UploadImageAsyncTask uploadImageAsyncTask = new UploadImageAsyncTask(contextRequireContext, uuid);
        Intrinsics.checkNotNull(uuid2);
        uploadImageAsyncTask.execute(new UploadImageParams(trim2, bitmap, uuid, uuid2));
    }

    private final void onItemClicked(AdapterView<?> adapterView, View view, int i, long j) {
        SLInventoryEntry item;
        InventoryFolderAdapter currentAdapter = this.adapter;
        if (currentAdapter == null || (item = currentAdapter.getItem(i)) == null) {
            return;
        }
        if (((inventoryToolsEnabled()
                        && this.invFilter.isActive())
                        || isSearchingScope())
                && InventoryFilterSelection.isFolderEntry(item)) {
            // Build 9.40: drill into the pruned tree, keeping the
            // filter and any multi-selection (navigateToFolder
            // would clear both). Folder links drill into their
            // target folder. Build 9.56: search-only drills
            // the same way, so Up returns to the flat results
            // with query and scroll intact instead of the
            // search being destroyed at drill-in.
            UUID target = item.isFolder ? item.uuid
                    : (item.isLink() && item.invType == 8
                            ? item.assetUUID : item.uuid);
            if (target != null) {
                captureScroll();
                this.filteredFolderStack.add(target);
                this.filteredFolderNames.add(
                        item.name != null ? item.name : "");
                this.scrollRestorePending = true;
                applyFilterAndSelection();
                updateLoadingStatus();
            }
            return;
        }
        if (this.invSelection.active && inventoryToolsEnabled()) {
            if (!InventoryFilterSelection.isFolderEntry(item)) {
                this.invSelection.toggle(item);
                applyFilterAndSelection();
            }
            return;
        }
        Debug.Printf("Inventory: Item click: item isFolder %b invType %d typeDefault %d assetType %d", Boolean.valueOf(item.isFolder), Integer.valueOf(item.invType), Integer.valueOf(item.typeDefault), Integer.valueOf(item.assetType));
        UUID uuid = null;
        if (item.isFolder && item.uuid != null) {
            uuid = item.uuid;
        } else if (item.isLink() && item.invType == 8) {
            uuid = item.assetUUID;
        }
        if (uuid != null) {
            navigateToFolder(uuid);
            return;
        }
        if (!isForSelectItem()) {
            // Build 9.55: do NOT clear search mode here.
            // Collapsing the search view fired setSearchString
            // (null), wiping the search scope, filtered stack
            // and selection -- returning from wear/add landed
            // back at the folder top. Keep the exact view;
            // capture scroll for the return.
            preserveScrollForReturn();
            FragmentActivity activity = getActivity();
            UserManager userManager = getUserManager();
            if (userManager != null) {
                DetailsActivity.Companion companion = DetailsActivity.INSTANCE;
                Intrinsics.checkNotNull(activity);
                companion.showEmbeddedDetails(activity, AssetInfoFragment.class, AssetInfoFragment.INSTANCE.makeSelection(userManager.getUserID(), item.uuid));
                return;
            }
            return;
        }
        InventoryActivity.SelectAction selectAction = getSelectAction();
        if (selectAction != null) {
            performSelectAction(item, selectAction);
            return;
        }
        UUID forTransferToUUID = forTransferToUUID();
        if (forTransferToUUID != null) {
            shareItem(item, forTransferToUUID);
            return;
        }
        FragmentActivity activity2 = getActivity();
        if (activity2 != null) {
            Intent intent = new Intent();
            intent.putExtra(SELECTED_INVENTORY_ENTRY, item);
            activity2.setResult(-1, intent);
            activity2.finish();
        }
    }

    private final void onSaveAsClicked(View view) {
        InventorySaveInfo currentSaveInfo = this.saveInfo;
        if (currentSaveInfo == null) {
            return;
        }
        if (currentSaveInfo.saveType == InventorySaveInfo.InventorySaveType.NotecardItem) {
            SLAgentCircuit data = this.agentCircuit.getData();
            UUIDPool.Companion companion = UUIDPool.INSTANCE;
            Bundle arguments = getArguments();
            Intrinsics.checkNotNull(arguments);
            UUID uuid = companion.getUUID(arguments.getString(FOLDER_ID_KEY));
            if (data == null || uuid == null) {
                return;
            }
            final ProgressDialog show = ProgressDialog.show(getContext(), null, getString(R.string.notecard_saving_contents), true, true);
            SLModules modules = data.getModules();
            Intrinsics.checkNotNull(modules);
            SLInventory inventory = modules.getInventory();
            UUID uuid2 = currentSaveInfo.notecardUUID;
            Intrinsics.checkNotNull(uuid2);
            UUID uuid3 = currentSaveInfo.saveItemUUID;
            Intrinsics.checkNotNull(uuid3);
            inventory.CopyInventoryFromNotecard(uuid2, uuid3, uuid, new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda13
                @Override // java.lang.Runnable
                public final void run() {
                    InventoryFragment.onSaveAsClicked$lambda$13(show, InventoryFragment.this);
                }
            });
            return;
        }
        if (currentSaveInfo.saveType == InventorySaveInfo.InventorySaveType.InventoryOffer) {
            SLAgentCircuit data2 = this.agentCircuit.getData();
            UUIDPool.Companion companion2 = UUIDPool.INSTANCE;
            Bundle arguments2 = getArguments();
            Intrinsics.checkNotNull(arguments2);
            UUID uuid4 = companion2.getUUID(arguments2.getString(FOLDER_ID_KEY));
            UserManager userManager = getUserManager();
            if (data2 == null || uuid4 == null || userManager == null) {
                return;
            }
            ChatMessage chatMessage = userManager.getChatterList().getActiveChattersManager().getChatMessage(currentSaveInfo.inventoryOfferMessageId);
            if (chatMessage != null) {
                SLChatEvent loadFromDatabaseObject = SLChatEvent.INSTANCE.loadFromDatabaseObject(chatMessage, userManager.getUserID());
                if (loadFromDatabaseObject instanceof SLChatInventoryItemOfferedEvent) {
                    Context contextRequireContext = requireContext();
                    Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
                    ((SLChatInventoryItemOfferedEvent) loadFromDatabaseObject).onOfferAccepted(contextRequireContext, userManager, uuid4);
                }
            }
            FragmentActivity activity = getActivity();
            if (activity != null) {
                activity.finish();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onSaveAsClicked$lambda$13(final ProgressDialog $show, final InventoryFragment this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        UIThreadExecutor.INSTANCE.getInstance().execute(new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda12
            @Override // java.lang.Runnable
            public final void run() {
                InventoryFragment.onSaveAsClicked$lambda$13$lambda$12($show, this$0);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onSaveAsClicked$lambda$13$lambda$12(ProgressDialog $show, InventoryFragment this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if ($show.isShowing()) {
            $show.dismiss();
            FragmentActivity activity = this$0.getActivity();
            if (activity != null) {
                activity.finish();
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        Intent intent;
        super.onActivityCreated(bundle);
        FragmentActivity activity = getActivity();
        if (activity != null && (intent = activity.getIntent()) != null) {
            this.saveInfo = (InventorySaveInfo) intent.getParcelableExtra("forSaveInfo");
        }
        View view = getView();
        if (view != null) {
            if (this.saveInfo == null || !folderActionsVisible()) {
                view.findViewById(R.id.save_as_layout).setVisibility(8);
                return;
            }
            view.findViewById(R.id.save_as_layout).setVisibility(0);
            View viewFindViewById = view.findViewById(R.id.save_as_message);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
            InventorySaveInfo inventorySaveInfo = this.saveInfo;
            Intrinsics.checkNotNull(inventorySaveInfo);
            ((TextView) viewFindViewById).setText(getString(R.string.inventory_save_format, inventorySaveInfo.saveItemName));
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int i, int i2, Intent intent) {
        Uri data;
        super.onActivityResult(i, i2, intent);
        if (i != 10 || i2 != -1 || intent == null || (data = intent.getData()) == null) {
            return;
        }
        try {
            final String lastPathSegment = data.getLastPathSegment();
            Context context = getContext();
            Intrinsics.checkNotNull(context);
            final Bitmap bitmap = MediaStore.Images.Media.getBitmap(context.getContentResolver(), data);
            final UserManager userManager = getUserManager();
            SLAgentCircuit activeAgentCircuit = userManager != null ? userManager.getActiveAgentCircuit() : null;
            UUIDPool.Companion companion = UUIDPool.INSTANCE;
            Bundle arguments = getArguments();
            Intrinsics.checkNotNull(arguments);
            final UUID uuid = companion.getUUID(arguments.getString(FOLDER_ID_KEY));
            if (activeAgentCircuit != null) {
                SLModules modules = activeAgentCircuit.getModules();
                Intrinsics.checkNotNull(modules);
                int uploadCost = modules.getFinancialInfo().getUploadCost();
                if (uploadCost == 0) {
                    Intrinsics.checkNotNull(bitmap);
                    Intrinsics.checkNotNull(userManager);
                    uploadImage(lastPathSegment, bitmap, userManager.getUserID(), uuid);
                } else {
                    AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
                    builder.setMessage(getString(R.string.upload_confirm_question, Integer.valueOf(uploadCost))).setCancelable(true).setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda0
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i3) {
                            InventoryFragment.onActivityResult$lambda$14(InventoryFragment.this, lastPathSegment, bitmap, userManager, uuid, dialogInterface, i3);
                        }
                    }).setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda9
                        @Override // android.content.DialogInterface.OnClickListener
                        public final void onClick(DialogInterface dialogInterface, int i3) {
                            dialogInterface.cancel();
                        }
                    });
                    builder.create().show();
                }
            }
        } catch (IOException e) {
            Debug.Warning(e);
            new AlertDialog.Builder(getContext()).setMessage(getString(R.string.failed_to_open_picture)).setCancelable(true).setNegativeButton("Dismiss", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda10
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i3) {
                    dialogInterface.cancel();
                }
            }).create().show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onActivityResult$lambda$14(InventoryFragment this$0, String $lastPathSegment, Bitmap $bitmap, UserManager $userManager, UUID $uuid, DialogInterface dialogInterface, int i3) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.dismiss();
        Intrinsics.checkNotNull($bitmap);
        Intrinsics.checkNotNull($userManager);
        this$0.uploadImage($lastPathSegment, $bitmap, $userManager.getUserID(), $uuid);
    }

    private UUID currentAgentId() {
        FragmentActivity activity = getActivity();
        if (activity == null) {
            return null;
        }
        return ActivityUtils.getActiveAgentID(
                activity.getIntent());
    }

    private boolean normalBrowsingMode() {
        return !isForSelectItem() && !isSaveMode();
    }

    /** Build 9.58 (R1/R2): snapshot browsing state into
     * the retained holder. Only the tools fragment
     * writes (one-panel master or split details), so the
     * split folders pane cannot clobber filter/selection
     * with its empty state. */
    private void writeRetainedBrowsingState(UUID agentId) {
        if (agentId == null || !normalBrowsingMode()
                || !inventoryToolsEnabled()) {
            return;
        }
        captureScroll();
        Bundle state = new Bundle();
        onSaveInstanceState(state);
        retainedAgentId = agentId;
        Bundle arguments = getArguments();
        retainedArguments = arguments != null
                ? new Bundle(arguments) : null;
        retainedState = state;
    }

    /** Seed from retained state. With seedArguments the
     * folder/search come too (fresh drawer re-entry);
     * without, only filter/stack/scrolls/selection seed
     * and only into an empty state whose folder/search
     * already match (pane-flip counterpart, R2). */
    private boolean seedRetainedBrowsingState(UUID agentId,
            boolean seedArguments) {
        if (agentId == null || retainedState == null
                || retainedArguments == null
                || !agentId.equals(retainedAgentId)
                || !normalBrowsingMode()) {
            return false;
        }
        Bundle arguments = getArguments();
        if (arguments == null) {
            return false;
        }
        if (seedArguments) {
            if (arguments.getString(FOLDER_ID_KEY) != null
                    || arguments.getBoolean(IS_SEARCHING_KEY)) {
                // explicit entry (folder intent) wins
                return false;
            }
            boolean master = arguments.getBoolean(
                    IS_MASTER_FRAGMENT);
            arguments.putAll(retainedArguments);
            arguments.putBoolean(IS_MASTER_FRAGMENT, master);
        } else {
            String folder = arguments.getString(FOLDER_ID_KEY);
            String retainedFolder = retainedArguments
                    .getString(FOLDER_ID_KEY);
            String search = arguments.getString(
                    SEARCH_STRING_KEY);
            String retainedSearch = retainedArguments
                    .getString(SEARCH_STRING_KEY);
            boolean folderMatches = folder == null
                    ? retainedFolder == null
                    : folder.equals(retainedFolder);
            boolean searchMatches = search == null
                    ? retainedSearch == null
                    : search.equals(retainedSearch);
            if (!folderMatches || !searchMatches
                    || this.invFilter.isActive()
                    || !this.filteredFolderStack.isEmpty()
                    || this.invSelection.active) {
                return false;
            }
        }
        restoreBrowsingState(retainedState);
        return true;
    }

    private void restoreBrowsingState(Bundle bundle) {
        this.invFilter.category =
                bundle.getInt("invFilterCategory", 0);
        this.invFilter.worn = bundle.getInt("invFilterWorn", 0);
        this.invFilter.recent =
                bundle.getInt("invFilterRecent", 0);
        this.invFilter.links =
                bundle.getInt("invFilterLinks", 0);
        this.invSelection.active =
                bundle.getBoolean("invSelectionActive", false);
        ArrayList<String> stackUuids =
                bundle.getStringArrayList("invFilterFolderStack");
        ArrayList<String> stackNames =
                bundle.getStringArrayList("invFilterFolderNames");
        this.filteredFolderStack.clear();
        this.filteredFolderNames.clear();
        if (stackUuids != null && stackNames != null
                && stackUuids.size() == stackNames.size()) {
            for (int i = 0; i < stackUuids.size(); i++) {
                try {
                    this.filteredFolderStack.add(
                            UUID.fromString(stackUuids.get(i)));
                    this.filteredFolderNames.add(
                            stackNames.get(i));
                } catch (IllegalArgumentException ignored) {
                    this.filteredFolderStack.clear();
                    this.filteredFolderNames.clear();
                    break;
                }
            }
        }
        ArrayList<String> scrollKeys =
                bundle.getStringArrayList("invScrollKeys");
        ArrayList<String> scrollVals =
                bundle.getStringArrayList("invScrollVals");
        if (scrollKeys != null && scrollVals != null
                && scrollKeys.size() == scrollVals.size()) {
            for (int i = 0; i < scrollKeys.size(); i++) {
                String[] parts = scrollVals.get(i).split(":");
                try {
                    UUID anchor = parts[0].isEmpty() ? null
                            : UUID.fromString(parts[0]);
                    this.savedScrolls.put(scrollKeys.get(i),
                            new SavedScroll(anchor,
                                    Integer.parseInt(parts[1]),
                                    Integer.parseInt(parts[2])));
                } catch (RuntimeException ignored) {
                }
            }
        }
        ArrayList<String> uuids =
                bundle.getStringArrayList("invSelectionUuids");
        if (uuids != null && !uuids.isEmpty()) {
            this.restoredSelectionUuids = new HashSet<>();
            for (String uuid : uuids) {
                try {
                    this.restoredSelectionUuids.add(
                            UUID.fromString(uuid));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    /** Build 9.58 (R1): Back pops the innermost
     * browsing layer before exiting -- selection, then
     * drilled pruned folder, then search, then filter,
     * then plain folder-up. Normal browsing only;
     * pickers keep back-to-caller. A detail page open
     * over the list owns Back first (details fragment
     * is not this fragment). */
    @Override
    public boolean onBackButtonPressed() {
        if (isHidden() || isDetached()) {
            return false;
        }
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            Fragment details = ((DetailsActivity) activity)
                    .getCurrentDetailsFragment();
            if (details != null && details != this) {
                return false;
            }
        }
        UUID parent = null;
        InventoryEntryList data = this.entryList.getData();
        SLInventoryEntry folder = data != null
                ? data.getFolderField() : null;
        if (folder != null && folder.parentUUID != null
                && !Objects.equal(folder.parentUUID,
                        UUIDPool.ZeroUUID)) {
            parent = folder.parentUUID;
        }
        int layer = backLayerDecision(normalBrowsingMode(),
                this.invSelection.active,
                this.filteredFolderStack.size(),
                isSearchingScope(), this.invFilter.isActive(),
                parent != null);
        switch (layer) {
            case BACK_SELECTION:
                this.invSelection.exit();
                this.restoredSelectionUuids = null;
                applyFilterAndSelection();
                return true;
            case BACK_DRILL:
                return navigateUpPrunedFolder();
            case BACK_SEARCH:
                captureScroll();
                if (activity instanceof InventoryActivity) {
                    ((InventoryActivity) activity)
                            .clearSearchMode$app_debug();
                }
                if (isSearchingScope()) {
                    setSearchString(null);
                }
                this.scrollRestorePending = true;
                applyFilterAndSelection();
                return true;
            case BACK_FILTER:
                captureScroll();
                this.invFilter.clear();
                this.filteredFolderStack.clear();
                this.filteredFolderNames.clear();
                this.scrollRestorePending = true;
                applyFilterAndSelection();
                updateLoadingStatus();
                return true;
            case BACK_FOLDER_UP:
                navigateToFolder(parent);
                return true;
            default:
                return false;
        }
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
        if (bundle != null) {
            restoreBrowsingState(bundle);
            // Build 9.58 (R2): pane flip -- this fragment
            // was restored with empty browsing state while
            // its counterpart held filter/selection/stack
            // (stranded in the folders pane or removed).
            // Seed the empty state from retained.
            seedRetainedBrowsingState(currentAgentId(), false);
        } else {
            // Build 9.58 (R1): fresh normal entry seeds
            // folder/search/filter/stack/scrolls/selection
            // from retained (drawer re-entry after Back).
            // Explicit folder entries and pickers do not.
            seedRetainedBrowsingState(currentAgentId(), true);
            if (!isMasterFragment()) {
                // split details created from master args
                seedRetainedBrowsingState(
                        currentAgentId(), false);
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt("invFilterCategory", this.invFilter.category);
        bundle.putInt("invFilterWorn", this.invFilter.worn);
        bundle.putInt("invFilterRecent", this.invFilter.recent);
        bundle.putInt("invFilterLinks", this.invFilter.links);
        bundle.putBoolean("invSelectionActive", this.invSelection.active);
        ArrayList<String> stackUuids = new ArrayList<>();
        for (UUID uuid : this.filteredFolderStack) {
            stackUuids.add(uuid.toString());
        }
        bundle.putStringArrayList("invFilterFolderStack", stackUuids);
        bundle.putStringArrayList("invFilterFolderNames",
                new ArrayList<>(this.filteredFolderNames));
        ArrayList<String> uuids = new ArrayList<>();
        for (UUID uuid : this.invSelection.uuids()) {
            uuids.add(uuid.toString());
        }
        if (this.restoredSelectionUuids != null) {
            for (UUID uuid : this.restoredSelectionUuids) {
                if (!this.invSelection.contains(uuid)) {
                    uuids.add(uuid.toString());
                }
            }
        }
        bundle.putStringArrayList("invSelectionUuids", uuids);
        captureScroll();
        ArrayList<String> scrollKeys = new ArrayList<>();
        ArrayList<String> scrollVals = new ArrayList<>();
        for (Map.Entry<String, SavedScroll> e
                : this.savedScrolls.entrySet()) {
            scrollKeys.add(e.getKey());
            SavedScroll v = e.getValue();
            scrollVals.add((v.anchorUuid != null
                    ? v.anchorUuid.toString() : "")
                    + ":" + v.position + ":" + v.offsetPx);
        }
        bundle.putStringArrayList("invScrollKeys", scrollKeys);
        bundle.putStringArrayList("invScrollVals", scrollVals);
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        Intrinsics.checkNotNullParameter(menuInflater, "menuInflater");
        super.onCreateOptionsMenu(menu, menuInflater);
        if (folderActionsVisible()) {
            menuInflater.inflate(R.menu.inventory_fragment_menu, menu);
            ImmutableMap.Builder builder = new ImmutableMap.Builder();
            for (int i : folderActionIds) {
                builder.put(Integer.valueOf(i), menu.findItem(i));
            }
            ImmutableMap<Integer, MenuItem> immutableMapBuild = builder.build();
            Intrinsics.checkNotNullExpressionValue(immutableMapBuild, "build(...)");
            this.folderActionMenuItems = immutableMapBuild;
            updateFolderActionItems();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        Debug.Printf("InventoryFragment: onCreateView", new Object[0]);
        View inflate = layoutInflater.inflate(R.layout.inventory_folder, viewGroup, false);
        LoadableMonitor loadableMonitor = this.loadableMonitor;
        View viewFindViewById = inflate.findViewById(R.id.loading_layout);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type com.lumiyaviewer.lumiya.ui.common.LoadingLayout");
        loadableMonitor.setLoadingLayout((LoadingLayout) viewFindViewById, getString(R.string.no_folder_selected), getString(R.string.inventory_folder_fail));
        InventoryFolderAdapter newAdapter = new InventoryFolderAdapter(layoutInflater, false);
        this.adapter = newAdapter;
        // BUILD 9.42: a recreated view gets a fresh adapter;
        // seed it from the retained entry list so it never
        // sits blank-empty waiting for redelivery (the
        // subscription redelivery replaces it when it lands).
        if (this.lastEntryList != null) {
            newAdapter.setData(this.lastEntryList);
        }
        View viewFindViewById2 = inflate.findViewById(R.id.item_list);
        Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.ListView");
        ((ListView) viewFindViewById2).setAdapter((ListAdapter) newAdapter);
        View viewFindViewById3 = inflate.findViewById(R.id.item_list);
        Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.ListView");
        ((ListView) viewFindViewById3).setOnItemClickListener(this.itemClickListener);
        ((ListView) viewFindViewById3).setOnItemLongClickListener(
                (parent, view, position, id) -> onItemLongClicked(position));
        this.itemListView = (ListView) viewFindViewById3;
        this.scrollRestorePending = true;
        inflate.findViewById(R.id.save_as_button).setOnClickListener(this.saveAsClickListener);
        buildInventoryBars(inflate);
        applyFilterAndSelection();
        if (getArguments() != null) {
            updateLoadingStatus();
        }
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (hidden) {
            captureScroll();
        } else {
            // One-panel back from item detail: fragment was
            // only hidden, no data apply may fire -- restore
            // here, after layout settles.
            this.scrollRestorePending = true;
            if (this.itemListView != null) {
                this.itemListView.post(
                        () -> restoreScrollIfPending());
            }
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        captureScroll();
        this.itemListView = null;
        super.onDestroyView();
    }

    @EventHandler
    public final void onInventorySortOrderChanged(InventorySortOrderChangedEvent inventorySortOrderChangedEvent) {
        Intrinsics.checkNotNullParameter(inventorySortOrderChangedEvent, "inventorySortOrderChangedEvent");
        if (getFragmentStarted()) {
            // Build 9.58 (R9): anchor the scroll across
            // the re-sort instead of index-preserving
            // into a differently ordered list.
            captureScroll();
            this.scrollRestorePending = true;
            showInventoryList(getInventoryQuery());
            applyFilterAndSelection();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        final SLInventoryEntry folder;
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        // Build 9.56: toolbar Up pops the pruned stack
        // (search drill included) before the folder gate --
        // during search the query folder field is null, so
        // the switch below never saw it. At the pruned root
        // Up is a no-op: it must not navigate the underlying
        // folder and reset the search/filter.
        if (menuItem.getItemId() == R.id.inventory_go_up_item
                && ((inventoryToolsEnabled()
                        && this.invFilter.isActive())
                        || isSearchingScope())) {
            navigateUpPrunedFolder();
            return true;
        }
        UserManager userManager = getUserManager();
        InventoryEntryList data = this.entryList.getData();
        if (data != null && userManager != null && (folder = data.getFolderField()) != null) {
            SLAgentCircuit data2 = this.agentCircuit.getData();
            switch (menuItem.getItemId()) {
                case R.id.inventory_folder_copy_item /* com.lumiyaviewer.lumiya.R.id.inventory_folder_copy_item */:
                    userManager.getInventoryManager().copyToClipboard(new InventoryManager.InventoryClipboardEntry(false, folder));
                    Toast.makeText(getContext(), R.string.copied_to_clipboard, 1).show();
                    return true;
                case R.id.inventory_folder_create_item /* com.lumiyaviewer.lumiya.R.id.inventory_folder_create_item */:
                    this.inventoryFragmentHelper.CreateNewFolder$app_debug(folder);
                    return true;
                case R.id.inventory_folder_create_landmark /* com.lumiyaviewer.lumiya.R.id.inventory_folder_create_landmark */:
                    this.inventoryFragmentHelper.CreateNewLandmark$app_debug(folder);
                    return true;
                case R.id.inventory_folder_create_notecard /* com.lumiyaviewer.lumiya.R.id.inventory_folder_create_notecard */:
                    FragmentActivity activity = getActivity();
                    Intrinsics.checkNotNull(activity);
                    NotecardEditActivity.Companion companion = NotecardEditActivity.INSTANCE;
                    Context contextRequireContext = requireContext();
                    Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
                    activity.startActivity(companion.createIntent(contextRequireContext, userManager.getUserID(), folder.uuid, null, false, null, 0));
                    return true;
                case R.id.inventory_folder_cut_item /* com.lumiyaviewer.lumiya.R.id.inventory_folder_cut_item */:
                    userManager.getInventoryManager().copyToClipboard(new InventoryManager.InventoryClipboardEntry(true, folder));
                    Toast.makeText(getContext(), R.string.copied_to_clipboard, 1).show();
                    return true;
                case R.id.inventory_folder_delete_item /* com.lumiyaviewer.lumiya.R.id.inventory_folder_delete_item */:
                    this.inventoryFragmentHelper.DeleteInventoryEntry$app_debug(folder, new Runnable() { // from class: com.lumiyaviewer.lumiya.ui.inventory.InventoryFragment$$ExternalSyntheticLambda11
                        @Override // java.lang.Runnable
                        public final void run() {
                            InventoryFragment.onOptionsItemSelected$lambda$17(folder, InventoryFragment.this);
                        }
                    });
                    return true;
                case R.id.inventory_folder_paste_as_link_item /* com.lumiyaviewer.lumiya.R.id.inventory_folder_paste_as_link_item */:
                    InventoryManager.InventoryClipboardEntry data4 = this.clipboardEntry.getData();
                    if (data4 != null && data2 != null) {
                        SLModules modules = data2.getModules();
                        Intrinsics.checkNotNull(modules);
                        SLInventory inventory = modules.getInventory();
                        UUID uuid = data4.inventoryEntry.uuid;
                        Intrinsics.checkNotNull(uuid);
                        inventory.LinkInventoryItem(folder, uuid, data4.inventoryEntry.isFolder ? SLInventoryType.IT_CATEGORY.getTypeCode() : data4.inventoryEntry.invType, (data4.inventoryEntry.isFolder ? SLAssetType.AT_LINK_FOLDER : SLAssetType.AT_LINK).getTypeCode(), data4.inventoryEntry.name, data4.inventoryEntry.description);
                    }
                    return true;
                case R.id.inventory_folder_paste_item /* com.lumiyaviewer.lumiya.R.id.inventory_folder_paste_item */:
                    InventoryManager.InventoryClipboardEntry data3 = this.clipboardEntry.getData();
                    if (data3 != null && data2 != null) {
                        if (data3.isCut) {
                            SLModules modules2 = data2.getModules();
                            Intrinsics.checkNotNull(modules2);
                            modules2.getInventory().MoveInventoryItem(data3.inventoryEntry, folder);
                            userManager.getInventoryManager().copyToClipboard(null);
                        } else {
                            SLModules modules3 = data2.getModules();
                            Intrinsics.checkNotNull(modules3);
                            modules3.getInventory().CopyInventoryItem(data3.inventoryEntry, folder);
                        }
                    }
                    return true;
                case R.id.inventory_folder_rename_item /* com.lumiyaviewer.lumiya.R.id.inventory_folder_rename_item */:
                    this.inventoryFragmentHelper.RenameInventoryEntry$app_debug(folder);
                    return true;
                case R.id.inventory_folder_share_item /* com.lumiyaviewer.lumiya.R.id.inventory_folder_share_item */:
                    this.inventoryFragmentHelper.ShareInventoryEntry$app_debug(folder);
                    return true;
                case R.id.inventory_folder_upload_picture /* com.lumiyaviewer.lumiya.R.id.inventory_folder_upload_picture */:
                    selectPictureForUpload();
                    return true;
                case R.id.inventory_go_up_item /* com.lumiyaviewer.lumiya.R.id.inventory_go_up_item */:
                    if (navigateUpPrunedFolder()) {
                        return true;
                    }
                    if (folder.parentUUID != null && !Objects.equal(folder.parentUUID, UUIDPool.ZeroUUID)) {
                        Debug.Printf("InventoryFragment: navigate up to %s (current is %s)", folder.parentUUID, folder.uuid);
                        UUID uuid2 = folder.parentUUID;
                        Intrinsics.checkNotNull(uuid2);
                        navigateToFolder(uuid2);
                    }
                    return true;
            }
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onOptionsItemSelected$lambda$17(SLInventoryEntry $folder, InventoryFragment this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if ($folder.parentUUID != null && !Objects.equal($folder.parentUUID, UUIDPool.ZeroUUID)) {
            UUID uuid = $folder.parentUUID;
            Intrinsics.checkNotNull(uuid);
            this$0.navigateToFolder(uuid);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onPrepareOptionsMenu(Menu menu) {
        Intrinsics.checkNotNullParameter(menu, "menu");
        super.onPrepareOptionsMenu(menu);
        updateFolderActionItems();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentWithTitle, com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        EventBus.INSTANCE.getInstance().subscribe(this);
        this.scrollRestorePending = true;
        showInventoryList(getInventoryQuery());
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.StateAwareFragment, androidx.fragment.app.Fragment
    public void onStop() {
        captureScroll();
        writeRetainedBrowsingState(currentAgentId());
        showInventoryList(null);
        EventBus.INSTANCE.getInstance().unsubscribe(this);
        super.onStop();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.ReloadableFragment
    public void setFragmentArgs(Intent intent, Bundle bundle) {
        Debug.Printf("InventoryFragment: setFragmentArgs '%s'", bundle);
        if (bundle != null) {
            Bundle arguments = getArguments();
            Intrinsics.checkNotNull(arguments);
            String oldFolder = arguments.getString(FOLDER_ID_KEY);
            String oldSearch = arguments.getString(SEARCH_STRING_KEY);
            boolean wasSearching = arguments.getBoolean(
                    IS_SEARCHING_KEY);
            String newFolder = bundle.containsKey(FOLDER_ID_KEY)
                    ? bundle.getString(FOLDER_ID_KEY) : oldFolder;
            String newSearch = bundle.containsKey(SEARCH_STRING_KEY)
                    ? bundle.getString(SEARCH_STRING_KEY) : oldSearch;
            boolean folderChanging = oldFolder != null
                    && !oldFolder.equals(newFolder);
            boolean searchChanging = wasSearching
                    != bundle.getBoolean(IS_SEARCHING_KEY,
                            wasSearching)
                    || (oldSearch == null ? newSearch != null
                            : !oldSearch.equals(newSearch));
            // Build 9.56: capture under the old view identity
            // before mutating; a folder change carrying the
            // same search (split-screen master navigation)
            // keeps the drilled stack and filter.
            if (folderChanging || searchChanging) {
                captureScroll();
            }
            arguments.putAll(bundle);
            if (searchChanging || folderChanging) {
                // Build 9.58 (R5): navigation keeps drill
                // stack, filter and selection; a changed
                // query returns to the new search root
                // (9.56) but keeps filter/selection.
                if (searchChanging) {
                    this.filteredFolderStack.clear();
                    this.filteredFolderNames.clear();
                }
                this.scrollRestorePending = true;
                applyFilterAndSelection();
            }
        }
        if (getFragmentStarted()) {
            showInventoryList(getInventoryQuery());
        }
    }

    public final void setSearchString(String str) {
        String normalized = str != null ? str.trim() : null;
        if (normalized != null && normalized.isEmpty()) {
            normalized = null;
        }
        Bundle arguments = getArguments();
        Intrinsics.checkNotNull(arguments);
        // Build 9.56: re-dispatching the same query
        // (activity stop/start, rotation echo) is a no-op,
        // so the drilled stack, selection and scroll
        // survive backgrounding.
        String current = searchNameContains();
        if (normalized == null ? current == null
                : normalized.equals(current)) {
            arguments.putBoolean(IS_SEARCHING_KEY,
                    normalized != null);
            arguments.putString(SEARCH_STRING_KEY, normalized);
            return;
        }
        captureScroll();
        // Build 9.56 + 9.58 (R5): changing or clearing
        // the query returns to the new search root
        // (drill stack reset -- the stack was drilled
        // under the old query), but filter and selection
        // persist (Firestorm: clearing search does not
        // reset the filter, FIRE-5160; selection survives
        // refinement). Same-query re-dispatch above is
        // still a no-op keeping the stack.
        this.filteredFolderStack.clear();
        this.filteredFolderNames.clear();
        arguments.putBoolean(IS_SEARCHING_KEY,
                normalized != null);
        arguments.putString(SEARCH_STRING_KEY, normalized);
        this.scrollRestorePending = true;
        if (getFragmentStarted()) {
            showInventoryList(getInventoryQuery());
        }
    }
}
