package com.lumiyaviewer.lumiya.ui.outfits;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import com.lumiyaviewer.lumiya.slproto.modules.rlv.Perf9199;
import com.lumiyaviewer.lumiya.ui.common.DismissableAdapter;
import com.lumiyaviewer.lumiya.ui.common.SwipeDismissListViewTouchListener;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CurrentOutfitAdapter.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0005\b\u0000\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0002\u0010\u0005J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\b\u0010\u0011\u001a\u00020\u0010H\u0016J\u0012\u0010\u0012\u001a\u0004\u0018\u00010\f2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u0015\u001a\u00020\u00102\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J$\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u000f\u001a\u00020\u00102\b\u0010\u0018\u001a\u0004\u0018\u00010\u00172\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0016J\b\u0010\u001b\u001a\u00020\u000eH\u0016J\b\u0010\u001c\u001a\u00020\u000eH\u0016J\u0010\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\u0010\u0010\u001f\u001a\u00020\u001e2\b\u0010 \u001a\u0004\u0018\u00010\u0007J\u0016\u0010!\u001a\u00020\u001e2\u000e\u0010\"\u001a\n\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bR\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\n\u001a\b\u0012\u0004\u0012\u00020\f0\u000bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/outfits/CurrentOutfitAdapter;", "Landroid/widget/BaseAdapter;", "Lcom/lumiyaviewer/lumiya/ui/common/DismissableAdapter;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance;", "inflater", "Landroid/view/LayoutInflater;", "wornItems", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance$WornItem;", "canDismiss", "", "i", "", "getCount", "getItem", "getItemId", "", "getItemViewType", "getView", "Landroid/view/View;", "view", "viewGroup", "Landroid/view/ViewGroup;", "hasStableIds", "isEmpty", "onDismiss", "", "setAvatarAppearance", "sLAvatarAppearance", "setData", "immutableList", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CurrentOutfitAdapter extends BaseAdapter implements DismissableAdapter {
    private SLAvatarAppearance avatarAppearance;
    private final LayoutInflater inflater;
    private ImmutableList<SLAvatarAppearance.WornItem> wornItems;

    public CurrentOutfitAdapter(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(context);
        Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
        this.inflater = layoutInflaterFrom;
        ImmutableList<SLAvatarAppearance.WornItem> immutableListOf = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        this.wornItems = immutableListOf;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DismissableAdapter
    public boolean canDismiss(int i) {
        SLAvatarAppearance.WornItem item = getItem(i);
        if (item == null || this.avatarAppearance == null) {
            return false;
        }
        if (item.getWornOnValue() == null) {
            SLAvatarAppearance sLAvatarAppearance = this.avatarAppearance;
            Intrinsics.checkNotNull(sLAvatarAppearance);
            return sLAvatarAppearance.canDetachItem(item);
        }
        SLWearableType wornOnValue = item.getWornOnValue();
        Intrinsics.checkNotNull(wornOnValue);
        if (wornOnValue.isBodyPart()) {
            return false;
        }
        SLAvatarAppearance sLAvatarAppearance2 = this.avatarAppearance;
        Intrinsics.checkNotNull(sLAvatarAppearance2);
        SLWearableType wornOnValue2 = item.getWornOnValue();
        Intrinsics.checkNotNull(wornOnValue2);
        return sLAvatarAppearance2.canTakeItemOff(wornOnValue2);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.wornItems.size();
    }

    @Override // android.widget.Adapter
    public SLAvatarAppearance.WornItem getItem(int i) {
        if (i < 0 || i >= this.wornItems.size()) {
            return null;
        }
        return this.wornItems.get(i);
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        return i;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int i) {
        return 0;
    }

    @Override // android.widget.Adapter
    public View getView(int i, View view, ViewGroup viewGroup) {
        View view2 = (view == null || view.getId() == R.id.outfitItemLayout) ? view : null;
        View inflate = view2 == null ? this.inflater.inflate(R.layout.outfit_item, viewGroup, false) : view2;
        SLAvatarAppearance.WornItem wornItem = this.wornItems.get(i);
        View viewFindViewById = inflate.findViewById(R.id.itemNameTextView);
        Intrinsics.checkNotNull(viewFindViewById, "null cannot be cast to non-null type android.widget.TextView");
        ((TextView) viewFindViewById).setText(wornItem.getNameValue());
        if (wornItem.getWornOnValue() != null) {
            View viewFindViewById2 = inflate.findViewById(R.id.itemTypeIconView);
            Intrinsics.checkNotNull(viewFindViewById2, "null cannot be cast to non-null type android.widget.ImageView");
            ((ImageView) viewFindViewById2).setImageResource(R.drawable.inv_clothes);
            inflate.findViewById(R.id.itemTouchableIcon).setVisibility(8);
        } else {
            View viewFindViewById3 = inflate.findViewById(R.id.itemTypeIconView);
            Intrinsics.checkNotNull(viewFindViewById3, "null cannot be cast to non-null type android.widget.ImageView");
            ((ImageView) viewFindViewById3).setImageResource(R.drawable.inv_object);
            inflate.findViewById(R.id.itemTouchableIcon).setVisibility(wornItem.getIsTouchableValue() ? 0 : 8);
        }
        /* BUILD 9.201: the Detach button is shown
         * only when this specific attachment point
         * may detach (RLV @detach/@remattach check
         * via canDismiss); locked rows show no
         * button at all instead of a button that
         * then says unable to remove. Wearables
         * show Take off under the same rule; body
         * parts show neither. The button is a
         * label affordance: row tap / swipe keep
         * the existing removal paths. */
        Button detachButton9201 = null;
        if (inflate instanceof LinearLayout) {
            LinearLayout row9201 = (LinearLayout) inflate;
            for (int c = 0; c < row9201.getChildCount(); c++) {
                View child9201 = row9201.getChildAt(c);
                if ("detach9201".equals(child9201.getTag())) {
                    detachButton9201 = (Button) child9201;
                    break;
                }
            }
            if (detachButton9201 == null) {
                detachButton9201 =
                        new Button(inflate.getContext());
                detachButton9201.setTag("detach9201");
                detachButton9201.setClickable(false);
                detachButton9201.setFocusable(false);
                detachButton9201.setTextSize(13.0f);
                row9201.addView(detachButton9201,
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams
                                        .WRAP_CONTENT,
                                LinearLayout.LayoutParams
                                        .WRAP_CONTENT));
            }
        }
        if (detachButton9201 != null) {
            boolean removable9201 = canDismiss(i);
            detachButton9201.setText(
                    wornItem.getWornOnValue() != null
                            ? "Take off" : "Detach");
            detachButton9201.setVisibility(
                    removable9201 ? View.VISIBLE : View.GONE);
            if (!removable9201
                    && wornItem.getWornOnValue() == null) {
                Perf9199.detachButtonHidden9201++;
            }
        }
        SwipeDismissListViewTouchListener.Companion companion = SwipeDismissListViewTouchListener.INSTANCE;
        Intrinsics.checkNotNull(inflate);
        companion.restoreViewState(inflate);
        return inflate;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public boolean hasStableIds() {
        return false;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public boolean isEmpty() {
        return this.wornItems.isEmpty();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.DismissableAdapter
    public void onDismiss(int i) {
        SLAvatarAppearance.WornItem item = getItem(i);
        if (item == null || this.avatarAppearance == null) {
            return;
        }
        if (item.getWornOnValue() != null) {
            SLAvatarAppearance sLAvatarAppearance = this.avatarAppearance;
            Intrinsics.checkNotNull(sLAvatarAppearance);
            sLAvatarAppearance.TakeItemOff(item.getItemIDValue());
        } else {
            SLAvatarAppearance sLAvatarAppearance2 = this.avatarAppearance;
            Intrinsics.checkNotNull(sLAvatarAppearance2);
            sLAvatarAppearance2.DetachItem(item);
        }
    }

    public final void setAvatarAppearance(SLAvatarAppearance sLAvatarAppearance) {
        this.avatarAppearance = sLAvatarAppearance;
    }

    public final void setData(ImmutableList<SLAvatarAppearance.WornItem> immutableList) {
        ImmutableList<SLAvatarAppearance.WornItem> immutableListOf;
        if (immutableList == null) {
            immutableListOf = ImmutableList.of();
            Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        } else {
            immutableListOf = immutableList;
        }
        this.wornItems = immutableListOf;
        notifyDataSetChanged();
    }
}
