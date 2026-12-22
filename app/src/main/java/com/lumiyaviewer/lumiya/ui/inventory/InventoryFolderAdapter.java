package com.lumiyaviewer.lumiya.ui.inventory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Table;
import com.lumiyaviewer.lumiya.orm.InventoryDB;
import com.lumiyaviewer.lumiya.orm.InventoryEntryList;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearable;
import com.lumiyaviewer.lumiya.slproto.assets.SLWearableType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLAssetType;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryEntry;
import com.lumiyaviewer.lumiya.slproto.inventory.SLInventoryType;
import com.lumiyaviewer.lumiya.slproto.modules.SLAvatarAppearance;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: InventoryFolderAdapter.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u000f\b\u0016\u0018\u00002\u00020\u00012\u00020\u0002:\u00017B\u0015\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007J\b\u0010\u0019\u001a\u00020\u001aH\u0016J\u0012\u0010\u001b\u001a\u0004\u0018\u00010\u001c2\u0006\u0010\u001d\u001a\u00020\u001aH\u0016J\u0010\u0010\u001e\u001a\u00020\u001f2\u0006\u0010\u001d\u001a\u00020\u001aH\u0016J$\u0010 \u001a\u00020!2\u0006\u0010\u001d\u001a\u00020\u001a2\b\u0010\"\u001a\u0004\u0018\u00010!2\b\u0010#\u001a\u0004\u0018\u00010$H\u0016J\b\u0010%\u001a\u00020\u0006H\u0016J\u0010\u0010&\u001a\u00020\u00062\u0006\u0010'\u001a\u00020\u001cH\u0002J\u0010\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020!H\u0016J\u0012\u0010+\u001a\u00020)2\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0016J\u0012\u0010,\u001a\u00020)2\b\u0010-\u001a\u0004\u0018\u00010\u000bH\u0016J\u0012\u0010.\u001a\u00020)2\b\u0010/\u001a\u0004\u0018\u00010\rH\u0016J\u0012\u00100\u001a\u00020)2\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0016J\u001e\u00101\u001a\u00020)2\u0014\u00102\u001a\u0010\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u0013\u0018\u00010\u0011H\u0016J\u0012\u00103\u001a\u00020)2\b\u00104\u001a\u0004\u0018\u00010\u0012H\u0016J$\u00105\u001a\u00020)2\u001a\u00106\u001a\u0016\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u0018\u0018\u00010\u0016H\u0016R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u000fX\u0082\u000e¢\u0006\u0002\n\u0000R\u001c\u0010\u0010\u001a\u0010\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u0013\u0018\u00010\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\u0015\u001a\u0016\u0012\u0004\u0012\u00020\u0017\u0012\u0004\u0012\u00020\u0012\u0012\u0004\u0012\u00020\u0018\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000¨\u00068"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFolderAdapter;", "Landroid/widget/BaseAdapter;", "Landroid/view/View$OnClickListener;", "inflater", "Landroid/view/LayoutInflater;", "wornCheckboxes", "", "(Landroid/view/LayoutInflater;Z)V", "avatarAppearance", "Lcom/lumiyaviewer/lumiya/slproto/modules/SLAvatarAppearance;", "data", "Lcom/lumiyaviewer/lumiya/orm/InventoryEntryList;", "database", "Lcom/lumiyaviewer/lumiya/orm/InventoryDB;", "onItemCheckboxClickListener", "Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFolderAdapter$OnItemCheckboxClickListener;", "wornAttachments", "Lcom/google/common/collect/ImmutableMap;", "Ljava/util/UUID;", "", "wornOutfitFolder", "wornWearables", "Lcom/google/common/collect/Table;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearableType;", "Lcom/lumiyaviewer/lumiya/slproto/assets/SLWearable;", "getCount", "", "getItem", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "i", "getItemId", "", "getView", "Landroid/view/View;", "convertView", "viewGroup", "Landroid/view/ViewGroup;", "hasStableIds", "isItemWorn", "inventoryEntry", "onClick", "", "view", "setAvatarAppearance", "setData", "inventoryEntryList", "setDatabase", "inventoryDB", "setOnItemCheckboxClickListener", "setWornAttachments", "immutableMap", "setWornOutfitFolder", "uuid", "setWornWearables", "table", "OnItemCheckboxClickListener", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class InventoryFolderAdapter extends BaseAdapter implements View.OnClickListener {
    private SLAvatarAppearance avatarAppearance;
    private InventoryEntryList data;
    private InventoryDB database;
    private final LayoutInflater inflater;
    private OnItemCheckboxClickListener onItemCheckboxClickListener;
    private ImmutableMap<UUID, String> wornAttachments;
    private final boolean wornCheckboxes;
    private UUID wornOutfitFolder;
    private Table<SLWearableType, UUID, SLWearable> wornWearables;
    // Build 9.38: filtered view of data (null = unfiltered) and
    // multi-select rendering. Only InventoryFragment sets these;
    // the outfits worn-checkbox mode never does.
    private List<SLInventoryEntry> filteredData;
    private Set<UUID> selectionUuids;
    private boolean selectionActive;

    /* JADX INFO: compiled from: InventoryFolderAdapter.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/inventory/InventoryFolderAdapter$OnItemCheckboxClickListener;", "", "onItemCheckboxClicked", "", "inventoryEntry", "Lcom/lumiyaviewer/lumiya/slproto/inventory/SLInventoryEntry;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnItemCheckboxClickListener {
        void onItemCheckboxClicked(SLInventoryEntry inventoryEntry);
    }

    public InventoryFolderAdapter(LayoutInflater inflater, boolean wornCheckboxes) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        this.inflater = inflater;
        this.wornCheckboxes = wornCheckboxes;
        this.data = new InventoryEntryList();
    }

    private final boolean isItemWorn(SLInventoryEntry inventoryEntry) {
        return inventoryEntry.whatIsItemWornOn(this.wornAttachments, this.wornWearables, false) != null;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.filteredData != null ? this.filteredData.size() : this.data.size();
    }

    @Override // android.widget.Adapter
    public SLInventoryEntry getItem(int i) {
        if (this.filteredData != null) {
            return i >= 0 && i < this.filteredData.size() ? this.filteredData.get(i) : null;
        }
        /* BUILD 9.96: bounds-guard (closed cursor shrinks
         * the list under a stale position). */
        return i >= 0 && i < this.data.size()
                ? this.data.get(i) : null;
    }

    /** Build 9.38: show this filtered subset instead of the raw
     * query list; null restores the raw list. */
    public void setFilteredData(List<SLInventoryEntry> filtered) {
        this.filteredData = filtered;
        notifyDataSetChanged();
    }

    /** Build 9.38: multi-select rendering state (inventory only;
     * ignored while wornCheckboxes is on, i.e. in Outfits). */
    public void setSelection(Set<UUID> uuids, boolean active) {
        this.selectionUuids = uuids;
        this.selectionActive = active;
        notifyDataSetChanged();
    }

    @Override // android.widget.Adapter
    public long getItemId(int i) {
        SLInventoryEntry item = getItem(i);
        if (item != null) {
            return item.get_id();
        }
        return -1L;
    }

    /* BUILD 9.96: recycled row for a null entry must
     * not keep showing the previous item (stale name,
     * icons, worn marker, live checkbox). */
    private void blankRow996(View view) {
        TextView name = (TextView) view.findViewById(
                R.id.itemNameTextView);
        if (name != null) name.setText("");
        ImageView icon = (ImageView) view.findViewById(
                R.id.itemTypeIconView);
        if (icon != null) icon.setImageBitmap(null);
        ImageView sub = (ImageView) view.findViewById(
                R.id.itemSubTypeIconView);
        if (sub != null) sub.setImageBitmap(null);
        View worn = view.findViewById(R.id.itemWornIcon);
        if (worn != null) worn.setVisibility(View.GONE);
        CheckBox check = (CheckBox) view.findViewById(
                R.id.item_worn_checkbox);
        if (check != null) {
            check.setOnCheckedChangeListener(null);
            check.setOnClickListener(null);
            check.setChecked(false);
            check.setTag(R.id.tag_outfit_object, null);
            check.setVisibility(View.GONE);
        }
        view.setBackgroundResource(0);
    }

    @Override // android.widget.Adapter
    public View getView(int i, View convertView, ViewGroup viewGroup) {
        SLInventoryEntry resolvedEntry;
        int drawableResource;
        int subtypeDrawableResource;
        boolean showCheckbox;
        boolean z = true;
        View view = convertView == null ? this.inflater.inflate(R.layout.inventory_item, viewGroup, false) : convertView;
        SLInventoryEntry item = getItem(i);
        if (item == null) {
            blankRow996(view);
        }
        if (item != null) {
            TextView textView = (TextView) view.findViewById(R.id.itemNameTextView);
            textView.setText(item.name);
            int i4 = -1;
            int i5 = -1;
            if (item.assetType != SLAssetType.AT_LINK.getTypeCode() || this.database == null) {
                resolvedEntry = item;
            } else {
                InventoryDB inventoryDB = this.database;
                Intrinsics.checkNotNull(inventoryDB);
                SLInventoryEntry resolveLink = inventoryDB.resolveLink(item);
                if (resolveLink != null) {
                    i4 = resolveLink.getDrawableResource();
                    i5 = R.drawable.inv_link;
                    resolvedEntry = resolveLink;
                } else {
                    resolvedEntry = item;
                }
            }
            if (i4 < 0) {
                drawableResource = item.getDrawableResource();
                subtypeDrawableResource = item.getSubtypeDrawableResource();
            } else {
                drawableResource = i4;
                subtypeDrawableResource = i5;
            }
            if (drawableResource >= 0) {
                ((ImageView) view.findViewById(R.id.itemTypeIconView)).setImageResource(drawableResource);
                if (subtypeDrawableResource >= 0) {
                    ((ImageView) view.findViewById(R.id.itemSubTypeIconView)).setImageResource(subtypeDrawableResource);
                } else {
                    ((ImageView) view.findViewById(R.id.itemSubTypeIconView)).setImageBitmap(null);
                }
            } else {
                ((ImageView) view.findViewById(R.id.itemTypeIconView)).setImageBitmap(null);
                ((ImageView) view.findViewById(R.id.itemSubTypeIconView)).setImageBitmap(null);
            }
            if (this.wornOutfitFolder == null || !Objects.equal(this.wornOutfitFolder, item.uuid)) {
                textView.setTypeface(null, 0);
            } else {
                textView.setTypeface(null, 1);
            }
            if (this.wornCheckboxes) {
                if (item.assetType == SLAssetType.AT_OBJECT.getTypeCode() || ((item.isLink() && item.invType == SLInventoryType.IT_OBJECT.getTypeCode()) || item.isWearable() || resolvedEntry.assetType == SLAssetType.AT_OBJECT.getTypeCode())) {
                    showCheckbox = true;
                } else {
                    showCheckbox = resolvedEntry.isWearable();
                }
                if (showCheckbox) {
                    Object whatIsItemWornOn = resolvedEntry.whatIsItemWornOn(this.wornAttachments, this.wornWearables, false);
                    boolean z2 = whatIsItemWornOn != null;
                    boolean isBodyPart = whatIsItemWornOn instanceof SLWearableType ? ((SLWearableType) whatIsItemWornOn).isBodyPart() : false;
                    SLAvatarAppearance appearance = this.avatarAppearance;
                    if (appearance != null) {
                        if (z2) {
                            if (!resolvedEntry.isWearable()) {
                                z = appearance.canDetachItem(resolvedEntry);
                            } else if (appearance.canTakeItemOff(resolvedEntry)) {
                                z = !isBodyPart;
                            } else {
                                z = false;
                            }
                        }
                    } else {
                        z = false;
                    }
                    view.findViewById(R.id.item_worn_checkbox).setVisibility(0);
                    view.findViewById(R.id.item_worn_checkbox).setTag(R.id.tag_outfit_object, item);
                    ((CheckBox) view.findViewById(R.id.item_worn_checkbox)).setChecked(z2);
                    view.findViewById(R.id.item_worn_checkbox).setEnabled(z);
                    view.findViewById(R.id.item_worn_checkbox).setOnClickListener(this);
                } else {
                    view.findViewById(R.id.item_worn_checkbox).setVisibility(8);
                    view.findViewById(R.id.item_worn_checkbox).setTag(R.id.tag_outfit_object, null);
                }
            } else if (this.selectionActive && !this.wornCheckboxes
                    && !InventoryFilterSelection.isFolderEntry(item)) {
                // Build 9.38 multi-select: checkbox = selected (not
                // worn), row highlighted; taps are handled by the
                // list, so the checkbox itself is inert.
                boolean selected = this.selectionUuids != null
                        && item.uuid != null
                        && this.selectionUuids.contains(item.uuid);
                CheckBox checkBox = (CheckBox) view.findViewById(R.id.item_worn_checkbox);
                checkBox.setVisibility(0);
                checkBox.setChecked(selected);
                checkBox.setEnabled(true);
                checkBox.setClickable(false);
                checkBox.setFocusable(false);
                checkBox.setOnClickListener(null);
                view.findViewById(R.id.itemWornIcon).setVisibility(isItemWorn(item) ? 0 : 8);
                view.setBackgroundColor(selected ? 0x402196F3 : 0);
            } else {
                view.findViewById(R.id.item_worn_checkbox).setVisibility(8);
                view.findViewById(R.id.itemWornIcon).setVisibility(isItemWorn(item) ? 0 : 8);
                view.setBackgroundColor(0);
            }
        }
        Intrinsics.checkNotNull(view);
        return view;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public boolean hasStableIds() {
        return true;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        Intrinsics.checkNotNullParameter(view, "view");
        if (this.onItemCheckboxClickListener != null) {
            Object tag = view.getTag(R.id.tag_outfit_object);
            if (tag instanceof SLInventoryEntry) {
                OnItemCheckboxClickListener onItemCheckboxClickListener = this.onItemCheckboxClickListener;
                Intrinsics.checkNotNull(onItemCheckboxClickListener);
                onItemCheckboxClickListener.onItemCheckboxClicked((SLInventoryEntry) tag);
            }
        }
    }

    public void setAvatarAppearance(SLAvatarAppearance avatarAppearance) {
        this.avatarAppearance = avatarAppearance;
        notifyDataSetChanged();
    }

    public void setData(InventoryEntryList inventoryEntryList) {
        InventoryEntryList entryList = inventoryEntryList;
        if (entryList == null) {
            entryList = new InventoryEntryList();
        }
        this.data = entryList;
        notifyDataSetChanged();
    }

    public void setDatabase(InventoryDB inventoryDB) {
        this.database = inventoryDB;
        notifyDataSetChanged();
    }

    public void setOnItemCheckboxClickListener(OnItemCheckboxClickListener onItemCheckboxClickListener) {
        this.onItemCheckboxClickListener = onItemCheckboxClickListener;
    }

    public void setWornAttachments(ImmutableMap<UUID, String> immutableMap) {
        this.wornAttachments = immutableMap;
        notifyDataSetChanged();
    }

    public void setWornOutfitFolder(UUID uuid) {
        this.wornOutfitFolder = uuid;
        notifyDataSetChanged();
    }

    public void setWornWearables(Table<SLWearableType, UUID, SLWearable> table) {
        this.wornWearables = table;
        notifyDataSetChanged();
    }
}
