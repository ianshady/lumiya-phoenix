package com.lumiyaviewer.lumiya.ui.common;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.loader.app.LoaderManager;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.events.EventUserInfoChanged;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatFragment;
import com.lumiyaviewer.lumiya.ui.chat.ChatterDisplayInfo;
import com.lumiyaviewer.lumiya.ui.chat.contacts.ChatFragmentActivityFactory;
import com.lumiyaviewer.lumiya.ui.render.CardboardActivity;
import java.io.Closeable;
import java.io.IOException;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UserListFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\b&\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J \u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0003\u001a\u00020\u0004H$J\u0010\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012H\u0014J\b\u0010\u0013\u001a\u00020\u0014H\u0014J\u0012\u0010\u0015\u001a\u00020\u00102\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016J\u0012\u0010\u0018\u001a\u00020\u00102\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016J$\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001c2\b\u0010\u001d\u001a\u0004\u0018\u00010\u001e2\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016J\b\u0010\u001f\u001a\u00020\u0010H\u0016J\b\u0010 \u001a\u00020\u0010H\u0016J\u0010\u0010!\u001a\u00020\u00102\u0006\u0010\"\u001a\u00020#H\u0017J\b\u0010$\u001a\u00020\u0010H\u0002R\u001c\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0084\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\b¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/UserListFragment;", "Landroidx/fragment/app/Fragment;", "()V", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "getUserManager", "()Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "setUserManager", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;)V", "createListAdapter", "Landroid/widget/ListAdapter;", "context", "Landroid/content/Context;", "loaderManager", "Landroidx/loader/app/LoaderManager;", "handleUserDefaultAction", "", ChatterFragment.CHATTER_ID_KEY, "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterID;", "itemsMayBeDismissed", "", "onActivityCreated", "bundle", "Landroid/os/Bundle;", "onCreate", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "onStart", "onStop", "onUserInfoChanged", "eventUserInfoChanged", "Lcom/lumiyaviewer/lumiya/slproto/users/events/EventUserInfoChanged;", "updateListViews", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class UserListFragment extends Fragment {
    private UserManager userManager;

    protected abstract ListAdapter createListAdapter(Context context, LoaderManager loaderManager, UserManager userManager);

    protected final UserManager getUserManager() {
        return this.userManager;
    }

    protected final void setUserManager(UserManager userManager) {
        this.userManager = userManager;
    }

    private final void updateListViews() {
        ListView listView;
        View view = getView();
        if (view == null || (listView = (ListView) view.findViewById(R.id.contactList)) == null) {
            return;
        }
        listView.invalidateViews();
    }

    protected void handleUserDefaultAction(ChatterID chatterID) {
        Intrinsics.checkNotNullParameter(chatterID, "chatterID");
        if (this.userManager != null) {
            Bundle makeSelection = ChatFragment.INSTANCE.makeSelection(chatterID);
            Bundle arguments = getArguments();
            if (arguments != null && arguments.containsKey(CardboardActivity.VR_MODE_TAG)) {
                makeSelection.putBoolean(CardboardActivity.VR_MODE_TAG, arguments.getBoolean(CardboardActivity.VR_MODE_TAG));
            }
            DetailsActivity.INSTANCE.showDetails(getActivity(), ChatFragmentActivityFactory.INSTANCE.getInstance(), makeSelection);
        }
    }

    protected boolean itemsMayBeDismissed() {
        return false;
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        View view = getView();
        if (view != null) {
            ListView listView = (ListView) view.findViewById(R.id.contactList);
            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.lumiyaviewer.lumiya.ui.common.UserListFragment$$ExternalSyntheticLambda0
                @Override // android.widget.AdapterView.OnItemClickListener
                public final void onItemClick(AdapterView adapterView, View view2, int i, long j) {
                    UserListFragment.onActivityCreated$lambda$0(UserListFragment.this, adapterView, view2, i, j);
                }
            });
            registerForContextMenu(listView);
            if (itemsMayBeDismissed()) {
                Intrinsics.checkNotNull(listView);
                SwipeDismissListViewTouchListener swipeDismissListViewTouchListener = new SwipeDismissListViewTouchListener(listView, new SwipeDismissListViewTouchListener.DismissCallbacks() { // from class: com.lumiyaviewer.lumiya.ui.common.UserListFragment$onActivityCreated$swipeDismissListViewTouchListener$1
                    @Override // com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener.DismissCallbacks
                    public boolean canDismiss(ListView listView2, int i) {
                        Intrinsics.checkNotNullParameter(listView2, "listView2");
                        ListAdapter adapter = listView2.getAdapter();
                        if (adapter instanceof DismissableAdapter) {
                            return ((DismissableAdapter) adapter).canDismiss(i);
                        }
                        return false;
                    }

                    @Override // com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener.DismissCallbacks
                    public void onDismiss(ListView listView2, int i) {
                        Intrinsics.checkNotNullParameter(listView2, "listView2");
                        ListAdapter adapter = listView2.getAdapter();
                        if (adapter instanceof DismissableAdapter) {
                            ((DismissableAdapter) adapter).onDismiss(i);
                        }
                    }
                });
                listView.setOnTouchListener(swipeDismissListViewTouchListener);
                listView.setOnScrollListener(swipeDismissListViewTouchListener.makeScrollListener());
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onActivityCreated$lambda$0(UserListFragment this$0, AdapterView adapterView, View view, int i, long j) {
        ChatterID chatterID;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Object itemAtPosition = adapterView.getItemAtPosition(i);
        UserManager userManager = this$0.userManager;
        if ((itemAtPosition instanceof ChatterDisplayInfo) && userManager != null && (chatterID = ((ChatterDisplayInfo) itemAtPosition).getChatterID(userManager)) != null) {
            this$0.handleUserDefaultAction(chatterID);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.userManager = ActivityUtils.getUserManager(getArguments());
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        View viewInflate = layoutInflater.inflate(R.layout.contacts_group, viewGroup, false);
        Intrinsics.checkNotNullExpressionValue(viewInflate, "inflate(...)");
        return viewInflate;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        View view = getView();
        Debug.Printf("UserListFragment: onStart, rootView = %s", view);
        ListAdapter listAdapterCreateListAdapter = null;
        ListView listView = view != null ? (ListView) view.findViewById(R.id.contactList) : null;
        if (listView == null || listView.getAdapter() != null) {
            return;
        }
        UserManager userManager = ActivityUtils.getUserManager(getArguments());
        if (userManager != null) {
            FragmentActivity fragmentActivityRequireActivity = requireActivity();
            Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
            LoaderManager loaderManager = getLoaderManager();
            Intrinsics.checkNotNullExpressionValue(loaderManager, "getLoaderManager(...)");
            listAdapterCreateListAdapter = createListAdapter(fragmentActivityRequireActivity, loaderManager, userManager);
        }
        listView.setAdapter(listAdapterCreateListAdapter);
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        ListView listView;
        View view = getView();
        Debug.Printf("UserListFragment: onStop, rootView = %s", view);
        if (view != null && (listView = (ListView) view.findViewById(R.id.contactList)) != null) {
            ListAdapter adapter = listView.getAdapter();
            if (adapter instanceof Closeable) {
                try {
                    ((Closeable) adapter).close();
                } catch (IOException e) {
                    Debug.Warning(e);
                }
            }
            listView.setAdapter((ListAdapter) null);
        }
        super.onStop();
    }

    @EventHandler
    public void onUserInfoChanged(EventUserInfoChanged eventUserInfoChanged) {
        Intrinsics.checkNotNullParameter(eventUserInfoChanged, "eventUserInfoChanged");
        UserManager userManager = this.userManager;
        if (userManager != null && Intrinsics.areEqual(userManager.getUserID(), eventUserInfoChanged.agentUUID) && eventUserInfoChanged.isProfileChanged()) {
            updateListViews();
        }
    }
}
