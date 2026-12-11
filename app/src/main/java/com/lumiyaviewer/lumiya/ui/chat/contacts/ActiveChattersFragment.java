package com.lumiyaviewer.lumiya.ui.chat.contacts;

import android.content.Context;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.ListAdapter;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import androidx.loader.app.LoaderManager;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ConferencePicker;
import com.lumiyaviewer.lumiya.ui.common.UserListFragment;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ActiveChattersFragment.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J \u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\nH\u0014J\b\u0010\u000b\u001a\u00020\fH\u0014¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/chat/contacts/ActiveChattersFragment;", "Lcom/lumiyaviewer/lumiya/ui/common/UserListFragment;", "()V", "createListAdapter", "Landroid/widget/ListAdapter;", "context", "Landroid/content/Context;", "loaderManager", "Landroidx/loader/app/LoaderManager;", "userManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "itemsMayBeDismissed", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ActiveChattersFragment extends UserListFragment {
    @Override // com.lumiyaviewer.lumiya.ui.common.UserListFragment
    protected ListAdapter createListAdapter(Context context, LoaderManager loaderManager, UserManager userManager) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(loaderManager, "loaderManager");
        Intrinsics.checkNotNullParameter(userManager, "userManager");
        FragmentActivity fragmentActivityRequireActivity = requireActivity();
        Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
        return new ActiveChatsListAdapter(fragmentActivityRequireActivity, userManager);
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.UserListFragment
    protected boolean itemsMayBeDismissed() {
        return true;
    }

    // BUILD 9.8-diag: fresh conference start from the chats list.
    // Programmatic menu item (resources frozen; 980004 cannot
    // collide with 0x7f... resource ids).
    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setHasOptionsMenu(true);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater menuInflater) {
        super.onCreateOptionsMenu(menu, menuInflater);
        menu.add(Menu.NONE, 980004, 90, "New group chat…")
                .setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == 980004) {
            final UserManager userManager = getUserManager();
            if (userManager != null && getActivity() != null) {
                ConferencePicker.pickParticipants(requireContext(), userManager,
                        "New group chat", Collections.<UUID>emptyList(),
                        new ConferencePicker.OnPicked() {
                            @Override
                            public void onPicked(List<UUID> selected) {
                                if (selected.size() < 2) {
                                    Toast.makeText(requireContext(),
                                            "Pick at least two people for a group chat",
                                            Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                ConferencePicker.startAndOpen(requireActivity(),
                                        userManager, selected);
                            }
                        });
            }
            return true;
        }
        return super.onOptionsItemSelected(menuItem);
    }
}
