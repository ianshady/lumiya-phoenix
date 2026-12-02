package com.lumiyaviewer.lumiya.ui.objpopup;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.chat.ChatLayoutManager;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ObjectPopupsFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00122\u00020\u0001:\u0001\u0012B\u0005¢\u0006\u0002\u0010\u0002J\n\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0016J&\u0010\u0007\u001a\u0004\u0018\u00010\b2\u0006\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\f2\b\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0016J\b\u0010\u000f\u001a\u00020\u0010H\u0016J\b\u0010\u0011\u001a\u00020\u0010H\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsFragment;", "Landroidx/fragment/app/Fragment;", "()V", "itemTouchCallback", "Landroidx/recyclerview/widget/ItemTouchHelper$Callback;", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "savedInstanceState", "Landroid/os/Bundle;", "onStart", "", "onStop", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectPopupsFragment extends Fragment {
    private static final String AGENT_UUID_KEY = "agentUUID";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final ItemTouchHelper.Callback itemTouchCallback = new ItemTouchHelper.SimpleCallback(0, 12) { // from class: com.lumiyaviewer.lumiya.ui.objpopup.ObjectPopupsFragment$itemTouchCallback$1
        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
            Intrinsics.checkNotNullParameter(recyclerView, "recyclerView");
            Intrinsics.checkNotNullParameter(viewHolder, "viewHolder");
            Intrinsics.checkNotNullParameter(target, "target");
            return false;
        }

        @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
        public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
            RecyclerView recyclerView;
            RecyclerView.Adapter adapter;
            Intrinsics.checkNotNullParameter(viewHolder, "viewHolder");
            UserManager userManager = ObjectPopupsFragment.this.getUserManager();
            View view = ObjectPopupsFragment.this.getView();
            if (view == null || userManager == null || (recyclerView = (RecyclerView) view.findViewById(R.id.objectPopupsList)) == null || (adapter = recyclerView.getAdapter()) == null) {
                return;
            }
            int adapterPosition = viewHolder.getAdapterPosition();
            if (adapter instanceof ObjectPopupsAdapter) {
                userManager.getObjectPopupsManager().cancelObjectPopup(((ObjectPopupsAdapter) adapter).getObject(adapterPosition));
            }
        }
    };

    @JvmStatic
    public static final ObjectPopupsFragment create(UUID uuid) {
        return INSTANCE.create(uuid);
    }

    public UserManager getUserManager() {
        Bundle args = getArguments();
        if (args == null || !args.containsKey(AGENT_UUID_KEY)) {
            return null;
        }
        return UserManager.INSTANCE.getUserManager(UUID.fromString(args.getString(AGENT_UUID_KEY)));
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        View inflate = inflater.inflate(R.layout.object_popups_fragment_layout, container, false);
        RecyclerView recyclerView = (RecyclerView) inflate.findViewById(R.id.objectPopupsList);
        recyclerView.setHasFixedSize(true);
        Context context = inflater.getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        recyclerView.setLayoutManager(new ChatLayoutManager(context, 1, false));
        new ItemTouchHelper(this.itemTouchCallback).attachToRecyclerView(recyclerView);
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        RecyclerView recyclerView;
        super.onStart();
        UserManager userManager = getUserManager();
        View fragmentView = getView();
        if (userManager == null || fragmentView == null || (recyclerView = (RecyclerView) fragmentView.findViewById(R.id.objectPopupsList)) == null) {
            return;
        }
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        recyclerView.setAdapter(new ObjectPopupsAdapter(contextRequireContext, userManager.getObjectPopupsManager().getObjectPopups(), userManager));
    }

    @Override // androidx.fragment.app.Fragment
    public void onStop() {
        RecyclerView recyclerView;
        View fragmentView = getView();
        if (fragmentView != null && (recyclerView = (RecyclerView) fragmentView.findViewById(R.id.objectPopupsList)) != null) {
            recyclerView.setAdapter(null);
        }
        super.onStop();
    }

    /* JADX INFO: compiled from: ObjectPopupsFragment.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsFragment$Companion;", "", "()V", "AGENT_UUID_KEY", "", "create", "Lcom/lumiyaviewer/lumiya/ui/objpopup/ObjectPopupsFragment;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final ObjectPopupsFragment create(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            ObjectPopupsFragment objectPopupsFragment = new ObjectPopupsFragment();
            Bundle bundle = new Bundle();
            bundle.putString(ObjectPopupsFragment.AGENT_UUID_KEY, uuid.toString());
            objectPopupsFragment.setArguments(bundle);
            return objectPopupsFragment;
        }
    }
}
