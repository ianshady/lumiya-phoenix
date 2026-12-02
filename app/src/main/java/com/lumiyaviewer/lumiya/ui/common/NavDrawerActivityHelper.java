package com.lumiyaviewer.lumiya.ui.common;

import android.app.Activity;
import android.content.res.Configuration;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListAdapter;
import android.widget.ListView;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import com.lumiyaviewer.lumiya.phoenix.R;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NavDrawerActivityHelper.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0016\u0018\u00002\u00020\u0001:\u0001\u001eB\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u000b\u001a\u00020\fH\u0016J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J,\u0010\u0011\u001a\u00020\u000e2\n\u0010\u0012\u001a\u0006\u0012\u0002\b\u00030\u00132\u0006\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0016J\u0010\u0010\u001a\u001a\u00020\f2\u0006\u0010\u001b\u001a\u00020\u001cH\u0016J\b\u0010\u001d\u001a\u00020\u000eH\u0016R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerActivityHelper;", "Landroid/widget/AdapterView$OnItemClickListener;", "activity", "Landroid/app/Activity;", "(Landroid/app/Activity;)V", "drawerAdapter", "Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerAdapter;", "drawerLayout", "Landroidx/drawerlayout/widget/DrawerLayout;", "drawerToggle", "Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerActivityHelper$DrawerToggle;", "onBackPressed", "", "onConfigurationChanged", "", "configuration", "Landroid/content/res/Configuration;", "onItemClick", "adapterView", "Landroid/widget/AdapterView;", "view", "Landroid/view/View;", "i", "", "j", "", "onOptionsItemSelected", "menuItem", "Landroid/view/MenuItem;", "syncState", "DrawerToggle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class NavDrawerActivityHelper implements AdapterView.OnItemClickListener {
    private final NavDrawerAdapter drawerAdapter;
    private final DrawerLayout drawerLayout;
    private final DrawerToggle drawerToggle;

    /* JADX INFO: compiled from: NavDrawerActivityHelper.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\b\u0002\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\t¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/NavDrawerActivityHelper$DrawerToggle;", "Landroidx/appcompat/app/ActionBarDrawerToggle;", "activity", "Landroid/app/Activity;", "drawerLayout", "Landroidx/drawerlayout/widget/DrawerLayout;", "i", "", "i2", "(Landroid/app/Activity;Landroidx/drawerlayout/widget/DrawerLayout;II)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private static final class DrawerToggle extends ActionBarDrawerToggle {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DrawerToggle(Activity activity, DrawerLayout drawerLayout, int i, int i2) {
            super(activity, drawerLayout, i, i2);
            Intrinsics.checkNotNullParameter(activity, "activity");
            Intrinsics.checkNotNullParameter(drawerLayout, "drawerLayout");
        }
    }

    public NavDrawerActivityHelper(Activity activity) {
        ActionBar supportActionBar;
        Intrinsics.checkNotNullParameter(activity, "activity");
        DrawerLayout drawerLayout = (DrawerLayout) activity.findViewById(R.id.drawer_layout);
        this.drawerLayout = drawerLayout;
        if (drawerLayout == null) {
            this.drawerToggle = null;
            this.drawerAdapter = null;
            return;
        }
        DrawerToggle drawerToggle = new DrawerToggle(activity, drawerLayout, R.string.open_menu, R.string.close_menu);
        this.drawerToggle = drawerToggle;
        drawerLayout.setDrawerListener(drawerToggle);
        ListView listView = (ListView) drawerLayout.findViewById(R.id.left_drawer);
        if (listView != null) {
            this.drawerAdapter = new NavDrawerAdapter(activity);
            listView.setAdapter((ListAdapter) this.drawerAdapter);
            listView.setOnItemClickListener(this);
        } else {
            this.drawerAdapter = null;
        }
        if ((activity instanceof AppCompatActivity) && (supportActionBar = ((AppCompatActivity) activity).getSupportActionBar()) != null) {
            supportActionBar.setDisplayHomeAsUpEnabled(true);
            supportActionBar.setHomeButtonEnabled(true);
        }
    }

    public boolean onBackPressed() {
        if (this.drawerLayout == null || !this.drawerLayout.isDrawerOpen(this.drawerLayout.findViewById(R.id.left_drawer))) {
            return false;
        }
        this.drawerLayout.closeDrawers();
        return true;
    }

    public void onConfigurationChanged(Configuration configuration) {
        Intrinsics.checkNotNullParameter(configuration, "configuration");
        if (this.drawerToggle != null) {
            this.drawerToggle.onConfigurationChanged(configuration);
        }
    }

    @Override // android.widget.AdapterView.OnItemClickListener
    public void onItemClick(AdapterView<?> adapterView, View view, int i, long j) {
        Intrinsics.checkNotNullParameter(adapterView, "adapterView");
        Intrinsics.checkNotNullParameter(view, "view");
        if (this.drawerLayout != null) {
            this.drawerLayout.closeDrawers();
        }
        if (this.drawerAdapter != null) {
            this.drawerAdapter.onItemClick(adapterView, view, i, j);
        }
    }

    public boolean onOptionsItemSelected(MenuItem menuItem) {
        Intrinsics.checkNotNullParameter(menuItem, "menuItem");
        return this.drawerToggle != null && this.drawerToggle.onOptionsItemSelected(menuItem);
    }

    public void syncState() {
        if (this.drawerToggle != null) {
            this.drawerToggle.syncState();
        }
    }
}
