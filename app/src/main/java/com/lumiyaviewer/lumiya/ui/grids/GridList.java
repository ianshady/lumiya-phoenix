package com.lumiyaviewer.lumiya.ui.grids;

import kotlin.text.KtTextDefaults;

import android.content.Context;
import android.content.SharedPreferences;
import android.widget.ArrayAdapter;
import androidx.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.phoenix.R;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: GridList.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010!\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0016\u0018\u00002\u00020\u0001:\u0002\u001e\u001fB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u0007H\u0016J\u0010\u0010\r\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u0007H\u0016J\b\u0010\u000e\u001a\u00020\u0007H\u0016J\u0012\u0010\u000f\u001a\u0004\u0018\u00010\u00072\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u0014\u0010\u0012\u001a\u0004\u0018\u00010\u00072\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J\u0012\u0010\u0015\u001a\u00020\u00162\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J\u001e\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00070\u00182\u000e\u0010\u0019\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0018H\u0016J&\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00070\u00182\u000e\u0010\u0019\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u00182\u0006\u0010\u001a\u001a\u00020\u001bH\u0016J\b\u0010\u001c\u001a\u00020\u000bH\u0016J\b\u0010\u001d\u001a\u00020\u000bH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u0005\u001a\u0012\u0012\u0004\u0012\u00020\u00070\u0006j\b\u0012\u0004\u0012\u00020\u0007`\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\t\u001a\u0012\u0012\u0004\u0012\u00020\u00070\u0006j\b\u0012\u0004\u0012\u00020\u0007`\bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/grids/GridList;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "customGrids", "Ljava/util/ArrayList;", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;", "Lkotlin/collections/ArrayList;", "predefGrids", "addNewGrid", "", "gridInfo", "deleteGrid", "getDefaultGrid", "getGridByName", "str", "", "getGridByUUID", "uuid", "Ljava/util/UUID;", "getGridIndex", "", "getGridList", "", "list", "addPlaceholder", "", "loadGrids", "savePreferences", "GridArrayAdapter", "GridInfo", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GridList {
    private final Context context;
    private final ArrayList<GridInfo> customGrids;
    private final ArrayList<GridInfo> predefGrids;

    public GridList(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.customGrids = new ArrayList<>();
        this.predefGrids = new ArrayList<>();
        String[] stringArray = this.context.getResources().getStringArray(R.array.grids);
        Intrinsics.checkNotNullExpressionValue(stringArray, "getStringArray(...)");
        for (String str : stringArray) {
            Intrinsics.checkNotNull(str);
            List split = KtTextDefaults.split$default((CharSequence) str, new String[]{";"}, false, 0, 6, (Object) null);
            this.predefGrids.add(new GridInfo((String) split.get(0), (String) split.get(1), true, UUID.fromString((String) split.get(2))));
        }
        loadGrids();
    }

    /* JADX INFO: compiled from: GridList.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\b\u0016\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u001b\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00020\u0006¢\u0006\u0002\u0010\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridArrayAdapter;", "Landroid/widget/ArrayAdapter;", "Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;", "context", "Landroid/content/Context;", "list", "", "(Landroid/content/Context;Ljava/util/List;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class GridArrayAdapter extends ArrayAdapter<GridInfo> {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public GridArrayAdapter(Context context, List<GridInfo> list) {
            super(context, android.R.layout.simple_spinner_item, list);
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(list, "list");
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        }
    }

    /* JADX INFO: compiled from: GridList.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0012\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u00002\u00020\u0001B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006B+\b\u0016\u0012\u0006\u0010\u0007\u001a\u00020\u0005\u0012\b\u0010\b\u001a\u0004\u0018\u00010\u0005\u0012\u0006\u0010\t\u001a\u00020\n\u0012\b\u0010\u000b\u001a\u0004\u0018\u00010\f¢\u0006\u0002\u0010\rJ\u0006\u0010\u001b\u001a\u00020\nJ\u0006\u0010\u001c\u001a\u00020\nJ\u0006\u0010\u001d\u001a\u00020\nJ\u0016\u0010\u001e\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!2\u0006\u0010\u0004\u001a\u00020\u0005J\u000e\u0010\"\u001a\u00020\u001f2\u0006\u0010#\u001a\u00020\nJ\b\u0010$\u001a\u00020\u0005H\u0016R\u001a\u0010\u0007\u001a\u00020\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000e\u0010\u000f\"\u0004\b\u0010\u0010\u0011R\u001c\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R\u001c\u0010\b\u001a\u0004\u0018\u00010\u0005X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0016\u0010\u000f\"\u0004\b\u0017\u0010\u0011R\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u000e\u0010\u001a\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/grids/GridList$GridInfo;", "", "sharedPreferences", "Landroid/content/SharedPreferences;", "str", "", "(Landroid/content/SharedPreferences;Ljava/lang/String;)V", "gridName", "loginURL", "predefinedGrid", "", "gridUUID", "Ljava/util/UUID;", "(Ljava/lang/String;Ljava/lang/String;ZLjava/util/UUID;)V", "getGridName", "()Ljava/lang/String;", "setGridName", "(Ljava/lang/String;)V", "getGridUUID", "()Ljava/util/UUID;", "setGridUUID", "(Ljava/util/UUID;)V", "getLoginURL", "setLoginURL", "getPredefinedGrid", "()Z", "rawAllowUntrustedCertificates", "getAllowUntrustedCertificates", "isLindenGrid", "isPredefinedGrid", "saveToPreferences", "", "editor", "Landroid/content/SharedPreferences$Editor;", "setAllowUntrustedCertificates", "allowUntrustedCertificates", "toString", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static class GridInfo {
        private String gridName;
        private UUID gridUUID;
        private String loginURL;
        private final boolean predefinedGrid;
        private boolean rawAllowUntrustedCertificates;

        public final String getGridName() {
            return this.gridName;
        }

        public final void setGridName(String str) {
            Intrinsics.checkNotNullParameter(str, "<set-?>");
            this.gridName = str;
        }

        public final UUID getGridUUID() {
            return this.gridUUID;
        }

        public final void setGridUUID(UUID uuid) {
            this.gridUUID = uuid;
        }

        public final String getLoginURL() {
            return this.loginURL;
        }

        public final void setLoginURL(String str) {
            this.loginURL = str;
        }

        public final boolean getPredefinedGrid() {
            return this.predefinedGrid;
        }

        public GridInfo(SharedPreferences sharedPreferences, String str) {
            Intrinsics.checkNotNullParameter(sharedPreferences, "sharedPreferences");
            Intrinsics.checkNotNullParameter(str, "str");
            String string = sharedPreferences.getString(str + "_grid_name", "");
            this.gridName = string == null ? "" : string;
            this.loginURL = sharedPreferences.getString(str + "_login_url", "");
            this.predefinedGrid = false;
            this.gridUUID = UUID.fromString(sharedPreferences.getString(str + "_grid", ""));
            this.rawAllowUntrustedCertificates = sharedPreferences.getBoolean(str + "_allow_untrusted_certs", false);
        }

        public GridInfo(String gridName, String loginURL, boolean predefinedGrid, UUID gridUUID) {
            Intrinsics.checkNotNullParameter(gridName, "gridName");
            this.gridName = gridName;
            this.loginURL = loginURL;
            this.predefinedGrid = predefinedGrid;
            this.gridUUID = gridUUID;
        }

        public final boolean isLindenGrid() {
            return Intrinsics.areEqual(this.gridUUID, UUID.fromString("f14c5be7-0849-402c-946a-c80a52e9eccf"));
        }

        public final boolean getAllowUntrustedCertificates() {
            return this.rawAllowUntrustedCertificates && !isLindenGrid();
        }

        public final void setAllowUntrustedCertificates(boolean allowUntrustedCertificates) {
            this.rawAllowUntrustedCertificates = allowUntrustedCertificates;
        }

        public final boolean isPredefinedGrid() {
            return this.predefinedGrid;
        }

        public final void saveToPreferences(SharedPreferences.Editor editor, String str) {
            Intrinsics.checkNotNullParameter(editor, "editor");
            Intrinsics.checkNotNullParameter(str, "str");
            editor.putString(str + "_grid_name", this.gridName);
            editor.putString(str + "_login_url", this.loginURL);
            editor.putString(str + "_grid", String.valueOf(this.gridUUID));
            editor.putBoolean(str + "_allow_untrusted_certs", this.rawAllowUntrustedCertificates);
        }

        public String toString() {
            return this.gridName;
        }
    }

    public void addNewGrid(GridInfo gridInfo) {
        Intrinsics.checkNotNullParameter(gridInfo, "gridInfo");
        this.customGrids.add(gridInfo);
        savePreferences();
    }

    public void deleteGrid(GridInfo gridInfo) {
        Intrinsics.checkNotNullParameter(gridInfo, "gridInfo");
        this.customGrids.remove(gridInfo);
        savePreferences();
    }

    public GridInfo getDefaultGrid() {
        GridInfo gridInfo = this.predefGrids.get(0);
        Intrinsics.checkNotNullExpressionValue(gridInfo, "get(...)");
        return gridInfo;
    }

    public GridInfo getGridByName(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        for (GridInfo gridInfo : this.predefGrids) {
            if (Intrinsics.areEqual(gridInfo.getGridName(), str)) {
                return gridInfo;
            }
        }
        for (GridInfo gridInfo2 : this.customGrids) {
            if (Intrinsics.areEqual(gridInfo2.getGridName(), str)) {
                return gridInfo2;
            }
        }
        return null;
    }

    public GridInfo getGridByUUID(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        for (GridInfo gridInfo : this.predefGrids) {
            if (Intrinsics.areEqual(gridInfo.getGridUUID(), uuid)) {
                return gridInfo;
            }
        }
        for (GridInfo gridInfo2 : this.customGrids) {
            if (Intrinsics.areEqual(gridInfo2.getGridUUID(), uuid)) {
                return gridInfo2;
            }
        }
        return null;
    }

    public int getGridIndex(UUID uuid) {
        int i = 0;
        for (GridInfo gridInfo : this.predefGrids) {
            if (Intrinsics.areEqual(gridInfo.getGridUUID(), uuid)) {
                return i;
            }
            i++;
        }
        for (GridInfo gridInfo2 : this.customGrids) {
            if (Intrinsics.areEqual(gridInfo2.getGridUUID(), uuid)) {
                return i;
            }
            i++;
        }
        return 0;
    }

    public List<GridInfo> getGridList(List<GridInfo> list) {
        List<GridInfo> arrayList = list == null ? new ArrayList<>() : list;
        arrayList.clear();
        arrayList.addAll(this.predefGrids);
        arrayList.addAll(this.customGrids);
        return arrayList;
    }

    public List<GridInfo> getGridList(List<GridInfo> list, boolean addPlaceholder) {
        List<GridInfo> gridList = getGridList(list);
        if (addPlaceholder) {
            gridList.add(new GridInfo("Add another grid", null, false, null));
        }
        return gridList;
    }

    public void loadGrids() {
        this.customGrids.clear();
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this.context.getApplicationContext());
        int count = defaultSharedPreferences.getInt("custom_grid_1_count", 0);
        for (int j = 0; j < count; j++) {
            ArrayList<GridInfo> arrayList = this.customGrids;
            Intrinsics.checkNotNull(defaultSharedPreferences);
            arrayList.add(new GridInfo(defaultSharedPreferences, "custom_grid_1_" + j));
        }
    }

    public void savePreferences() {
        SharedPreferences.Editor edit = PreferenceManager.getDefaultSharedPreferences(this.context.getApplicationContext()).edit();
        edit.putInt("custom_grid_1_count", this.customGrids.size());
        int size = this.customGrids.size();
        for (int i = 0; i < size; i++) {
            GridInfo gridInfo = this.customGrids.get(i);
            Intrinsics.checkNotNull(edit);
            gridInfo.saveToPreferences(edit, "custom_grid_1_" + i);
        }
        edit.apply();
    }
}
