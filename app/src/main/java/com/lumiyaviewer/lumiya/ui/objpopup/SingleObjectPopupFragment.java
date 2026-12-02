package com.lumiyaviewer.lumiya.ui.objpopup;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.chat.generic.ChatEventViewHolder;
import com.lumiyaviewer.lumiya.slproto.chat.generic.SLChatEvent;
import com.lumiyaviewer.lumiya.slproto.users.manager.UserManager;
import com.lumiyaviewer.lumiya.ui.common.ActivityUtils;
import com.lumiyaviewer.lumiya.ui.common.ConnectedActivity;
import com.lumiyaviewer.lumiya.ui.common.SwipeDismissAdvancedBehavior;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SingleObjectPopupFragment.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\u0005¢\u0006\u0002\u0010\u0002J\n\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0002J\n\u0010\f\u001a\u0004\u0018\u00010\rH\u0002J\u0006\u0010\u000e\u001a\u00020\u000fJ&\u0010\u0010\u001a\u0004\u0018\u00010\u00112\u0006\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016J\b\u0010\u0018\u001a\u00020\u000fH\u0016J\b\u0010\u0019\u001a\u00020\u000fH\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objpopup/SingleObjectPopupFragment;", "Landroidx/fragment/app/Fragment;", "()V", "dismissListener", "Lcom/lumiyaviewer/lumiya/ui/common/SwipeDismissAdvancedBehavior$OnDismissListener;", "frameClickListener", "Landroid/view/View$OnClickListener;", "popupAdapter", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/ChatEventViewHolder;", "getEvent", "Lcom/lumiyaviewer/lumiya/slproto/chat/generic/SLChatEvent;", "getUserManager", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/UserManager;", "hideAndDismiss", "", "onCreateView", "Landroid/view/View;", "layoutInflater", "Landroid/view/LayoutInflater;", "viewGroup", "Landroid/view/ViewGroup;", "bundle", "Landroid/os/Bundle;", "onResume", "onStart", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SingleObjectPopupFragment extends Fragment {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private final View.OnClickListener frameClickListener = new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objpopup.SingleObjectPopupFragment$$ExternalSyntheticLambda0
        @Override // android.view.View.OnClickListener
        public final void onClick(View view) {
            SingleObjectPopupFragment.frameClickListener$lambda$0(SingleObjectPopupFragment.this, view);
        }
    };
    private final SwipeDismissAdvancedBehavior.OnDismissListener dismissListener = new SwipeDismissAdvancedBehavior.OnDismissListener() { // from class: com.lumiyaviewer.lumiya.ui.objpopup.SingleObjectPopupFragment$dismissListener$1
        @Override // com.lumiyaviewer.lumiya.ui.common.SwipeDismissAdvancedBehavior.OnDismissListener
        public void onDismiss(View view) {
            Intrinsics.checkNotNullParameter(view, "view");
            SingleObjectPopupFragment.this.hideAndDismiss();
        }

        @Override // com.lumiyaviewer.lumiya.ui.common.SwipeDismissAdvancedBehavior.OnDismissListener
        public void onDragStateChanged(int i) {
        }
    };
    private final RecyclerView.Adapter<ChatEventViewHolder> popupAdapter = new RecyclerView.Adapter<ChatEventViewHolder>() { // from class: com.lumiyaviewer.lumiya.ui.objpopup.SingleObjectPopupFragment$popupAdapter$1
        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public ChatEventViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
            Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
            throw new UnsupportedOperationException();
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public void onBindViewHolder(ChatEventViewHolder viewHolder, int position) {
            Intrinsics.checkNotNullParameter(viewHolder, "viewHolder");
        }

        @Override // androidx.recyclerview.widget.RecyclerView.Adapter
        public int getItemCount() {
            return 0;
        }
    };

    @JvmStatic
    public static final SingleObjectPopupFragment create(UUID uuid) {
        return INSTANCE.create(uuid);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void frameClickListener$lambda$0(SingleObjectPopupFragment this$0, View it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.hideAndDismiss();
    }

    private final SLChatEvent getEvent() {
        UserManager userManager = getUserManager();
        if (userManager != null) {
            return userManager.getObjectPopupsManager().getDisplayedObjectPopup();
        }
        return null;
    }

    private final UserManager getUserManager() {
        return ActivityUtils.getUserManager(getArguments());
    }

    public final void hideAndDismiss() {
        FragmentActivity fragmentActivity = getActivity();
        if (fragmentActivity instanceof ConnectedActivity) {
            ((ConnectedActivity) fragmentActivity).dismissSingleObjectPopup();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        SLChatEvent popup;
        Intrinsics.checkNotNullParameter(layoutInflater, "layoutInflater");
        boolean mustAnimatePopup = false;
        SLChatEvent displayedObjectPopup = null;
        View inflate = layoutInflater.inflate(R.layout.object_popups_single_fragment_layout, viewGroup, false);
        UserManager userManager = getUserManager();
        if (userManager != null && (popup = userManager.getObjectPopupsManager().getDisplayedObjectPopup()) != null) {
            displayedObjectPopup = popup;
            mustAnimatePopup = userManager.getObjectPopupsManager().mustAnimatePopup(popup);
        }
        if (displayedObjectPopup == null) {
            hideAndDismiss();
        } else {
            SLChatEvent popupEvent = displayedObjectPopup;
            View viewFindViewById = inflate.findViewById(R.id.single_object_popup_container);
            Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type androidx.coordinatorlayout.widget.CoordinatorLayout");
            CoordinatorLayout coordinatorLayout = (CoordinatorLayout) viewFindViewById;
            SLChatEvent.Companion companion = SLChatEvent.INSTANCE;
            LayoutInflater layoutInflaterFrom = LayoutInflater.from(getContext());
            Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
            ChatEventViewHolder createViewHolder = companion.createViewHolder(layoutInflaterFrom, popupEvent.getViewType().ordinal(), coordinatorLayout, this.popupAdapter);
            Intrinsics.checkNotNull(userManager);
            popupEvent.bindViewHolder(createViewHolder, userManager, null);
            coordinatorLayout.addView(createViewHolder.itemView);
            ViewGroup.LayoutParams layoutParams = createViewHolder.itemView.getLayoutParams();
            if (layoutParams instanceof CoordinatorLayout.LayoutParams) {
                SwipeDismissAdvancedBehavior swipeDismissAdvancedBehavior = new SwipeDismissAdvancedBehavior();
                swipeDismissAdvancedBehavior.setSwipeDirection(7);
                swipeDismissAdvancedBehavior.setListener(this.dismissListener);
                ((CoordinatorLayout.LayoutParams) layoutParams).setBehavior(swipeDismissAdvancedBehavior);
            }
            if (mustAnimatePopup) {
                createViewHolder.itemView.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.slide_from_above));
            }
        }
        View findViewById = inflate.findViewById(R.id.touch_capture_view);
        if (findViewById != null) {
            findViewById.setOnClickListener(this.frameClickListener);
        }
        return inflate;
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (getEvent() == null) {
            hideAndDismiss();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        if (getEvent() == null) {
            hideAndDismiss();
        }
    }

    /* JADX INFO: compiled from: SingleObjectPopupFragment.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0007¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objpopup/SingleObjectPopupFragment$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/ui/objpopup/SingleObjectPopupFragment;", "uuid", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SingleObjectPopupFragment create(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            SingleObjectPopupFragment singleObjectPopupFragment = new SingleObjectPopupFragment();
            singleObjectPopupFragment.setArguments(ActivityUtils.makeFragmentArguments(uuid, null));
            return singleObjectPopupFragment;
        }
    }
}
