package com.lumiyaviewer.lumiya.ui.common;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.chat.ChatNewActivity;
import com.lumiyaviewer.lumiya.ui.inventory.InventoryActivity;
import com.lumiyaviewer.lumiya.ui.login.LogoutDialog;
import com.lumiyaviewer.lumiya.ui.minimap.MinimapActivity;
import com.lumiyaviewer.lumiya.ui.myava.MyAvatarActivity;
import com.lumiyaviewer.lumiya.ui.objects.ObjectListNewActivity;
import com.lumiyaviewer.lumiya.ui.render.WorldViewActivity;
import com.lumiyaviewer.lumiya.ui.search.SearchGridActivity;
import com.lumiyaviewer.lumiya.ui.settings.SettingsActivity;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NavDrawerAdapter.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0004\b\u0000\u0018\u0000 \u00152\b\u0012\u0004\u0012\u00020\u00020\u00012\u00020\u0003:\u0003\u0015\u0016\u0017B\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\"\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\b\u0010\u000b\u001a\u0004\u0018\u00010\b2\u0006\u0010\f\u001a\u00020\rH\u0016J,\u0010\u000e\u001a\u00020\u000f2\n\u0010\u0010\u001a\u0006\u0012\u0002\b\u00030\u00112\u0006\u0010\u0012\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0013\u001a\u00020\u0014H\u0016¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerAdapter;", "Landroid/widget/ArrayAdapter;", "Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerAdapter$NavDrawerItem;", "Landroid/widget/AdapterView$OnItemClickListener;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "getView", "Landroid/view/View;", "position", "", "convertView", "parent", "Landroid/view/ViewGroup;", "onItemClick", "", "adapterView", "Landroid/widget/AdapterView;", "view", "id", "", "Companion", "NavDrawerActivityItem", "NavDrawerItem", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class NavDrawerAdapter extends ArrayAdapter<NavDrawerAdapter.NavDrawerItem> implements AdapterView.OnItemClickListener {
    private static final NavDrawerItem[] items = {new NavDrawerActivityItem(R.id.item_chat, R.attr.MenuIconLocalChatThemed, R.string.nav_chat, ChatNewActivity.class), new NavDrawerActivityItem(R.id.item_3d_view, R.attr.MenuIconWorldViewThemed, R.string.nav_3d_view, WorldViewActivity.class), new NavDrawerActivityItem(R.id.item_objects, R.attr.MenuIconObjectsThemed, R.string.nav_objects, ObjectListNewActivity.class), new NavDrawerActivityItem(R.id.item_inventory, R.attr.MenuIconInventoryThemed, R.string.nav_inventory, InventoryActivity.class), new NavDrawerActivityItem(R.id.item_minimap, R.attr.MenuIconMinimapThemed, R.string.nav_minimap, MinimapActivity.class), new NavDrawerItem(R.id.item_teleport_home, R.attr.MenuIconHomeThemed, R.string.nav_teleport_home) { // from class: com.lumiyaviewer.lumiya.ui.common.NavDrawerAdapter$Companion$items$1
        @Override // com.lumiyaviewer.lumiya.ui.common.NavDrawerAdapter.NavDrawerItem
        public void onClick(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            if (context instanceof Activity) {
                TeleportHomeDialog.show((Activity) context);
            }
        }
    }, new NavDrawerActivityItem(R.id.item_my_avatar, R.attr.MenuIconCardThemed, R.string.nav_my_avatar, MyAvatarActivity.class), new NavDrawerActivityItem(R.id.item_people_search, R.attr.MenuIconSearchThemed, R.string.nav_search, SearchGridActivity.class), new NavDrawerItem(R.id.item_windlight, R.attr.MenuIconWorldViewThemed, R.string.nav_windlight) { // BUILD 9.65: Windlight secondary menu
        @Override // com.lumiyaviewer.lumiya.ui.common.NavDrawerAdapter.NavDrawerItem
        public void onClick(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            if (context instanceof Activity) {
                WindlightDialog.show((Activity) context);
            }
        }
    }, new NavDrawerActivityItem(R.id.item_settings, R.attr.MenuIconSettingsThemed, R.string.nav_settings, SettingsActivity.class), new NavDrawerItem(R.id.item_signout, R.attr.MenuIconSignOffThemed, R.string.nav_signout) { // from class: com.lumiyaviewer.lumiya.ui.common.NavDrawerAdapter$Companion$items$2
        @Override // com.lumiyaviewer.lumiya.ui.common.NavDrawerAdapter.NavDrawerItem
        public void onClick(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            if (context instanceof Activity) {
                LogoutDialog.show((Activity) context);
            }
        }
    }};

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public NavDrawerAdapter(Context context) {
        super(context, R.layout.nav_drawer_list_item, items);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX INFO: compiled from: NavDrawerAdapter.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\b\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0010\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003¢\u0006\u0002\u0010\u0006J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\b¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerAdapter$NavDrawerItem;", "", "itemId", "", "iconId", "labelId", "(III)V", "getIconId", "()I", "getItemId", "getLabelId", "onClick", "", "context", "Landroid/content/Context;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class NavDrawerItem {
        private final int iconId;
        private final int itemId;
        private final int labelId;

        public NavDrawerItem(int itemId, int iconId, int labelId) {
            this.itemId = itemId;
            this.iconId = iconId;
            this.labelId = labelId;
        }

        public final int getIconId() {
            return this.iconId;
        }

        public final int getItemId() {
            return this.itemId;
        }

        public final int getLabelId() {
            return this.labelId;
        }

        public void onClick(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
        }
    }

    /* JADX INFO: compiled from: NavDrawerAdapter.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0002\u0018\u00002\u00020\u0001B)\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\n\u0010\u0006\u001a\u0006\u0012\u0002\b\u00030\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016R\u0015\u0010\u0006\u001a\u0006\u0012\u0002\b\u00030\u0007¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\n¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerAdapter$NavDrawerActivityItem;", "Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerAdapter$NavDrawerItem;", "itemId", "", "iconId", "labelId", "activityClass", "Ljava/lang/Class;", "(IIILjava/lang/Class;)V", "getActivityClass", "()Ljava/lang/Class;", "onClick", "", "context", "Landroid/content/Context;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class NavDrawerActivityItem extends NavDrawerItem {
        private final Class<?> activityClass;

        public final Class<?> getActivityClass() {
            return this.activityClass;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public NavDrawerActivityItem(int itemId, int iconId, int labelId, Class<?> activityClass) {
            super(itemId, iconId, labelId);
            Intrinsics.checkNotNullParameter(activityClass, "activityClass");
            this.activityClass = activityClass;
        }

        @Override // com.lumiyaviewer.lumiya.ui.common.NavDrawerAdapter.NavDrawerItem
        public void onClick(Context context) {
            UUID activeAgentID;
            Intrinsics.checkNotNullParameter(context, "context");
            Intent intent = new Intent(context, this.activityClass);
            intent.addFlags(131072);
            if ((context instanceof Activity) && (activeAgentID = ActivityUtils.getActiveAgentID(((Activity) context).getIntent())) != null) {
                intent.putExtra("activeAgentUUID", activeAgentID.toString());
            }
            context.startActivity(intent);
        }
    }

    @Override // android.widget.ArrayAdapter, android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        View view;
        Intrinsics.checkNotNullParameter(parent, "parent");
        NavDrawerItem navDrawerItem = getItem(position);
        if (navDrawerItem == null) {
            return convertView == null ? new View(getContext()) : convertView;
        }
        if (convertView != null) {
            view = convertView;
        } else {
            Object systemService = getContext().getSystemService("layout_inflater");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.LayoutInflater");
            view = ((LayoutInflater) systemService).inflate(R.layout.nav_drawer_list_item, parent, false);
            Intrinsics.checkNotNullExpressionValue(view, "inflate(...)");
        }
        TypedValue typedValue = new TypedValue();
        getContext().getTheme().resolveAttribute(navDrawerItem.getIconId(), typedValue, true);
        ((TextView) view.findViewById(R.id.navDrawerItemName)).setText(getContext().getString(navDrawerItem.getLabelId()));
        ((ImageView) view.findViewById(R.id.navDrawerItemIcon)).setImageResource(typedValue.resourceId);
        return view;
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int position, long id) {
        Intrinsics.checkNotNullParameter(adapterView, "adapterView");
        Intrinsics.checkNotNullParameter(view, "view");
        NavDrawerItem navDrawerItem = getItem(position);
        if (navDrawerItem != null) {
            Context context = adapterView.getContext();
            Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
            navDrawerItem.onClick(context);
        }
    }
}
