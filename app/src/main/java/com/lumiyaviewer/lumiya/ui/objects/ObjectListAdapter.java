package com.lumiyaviewer.lumiya.ui.objects;

import android.content.Context;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ExpandableListView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.slproto.objects.SLAvatarObjectDisplayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLObjectDisplayInfo;
import com.lumiyaviewer.lumiya.slproto.objects.SLPrimObjectDisplayInfo;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: ObjectListAdapter.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0010\u0018\u0000 \"2\u00020\u0001:\u0001\"B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u001a\u0010\b\u001a\u0004\u0018\u00010\u00072\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\nH\u0016J\u0018\u0010\f\u001a\u00020\r2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\nH\u0016J4\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\n2\u0006\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u000f2\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J\u0010\u0010\u0015\u001a\u00020\n2\u0006\u0010\t\u001a\u00020\nH\u0016J\u000e\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006H\u0016J\u0010\u0010\u0017\u001a\u00020\u00072\u0006\u0010\t\u001a\u00020\nH\u0016J\b\u0010\u0018\u001a\u00020\nH\u0016J\u0010\u0010\u0019\u001a\u00020\r2\u0006\u0010\t\u001a\u00020\nH\u0016J,\u0010\u001a\u001a\u00020\u000f2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u000f2\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J$\u0010\u001b\u001a\u00020\u000f2\u0006\u0010\u001c\u001a\u00020\u00072\b\u0010\u0012\u001a\u0004\u0018\u00010\u000f2\b\u0010\u0013\u001a\u0004\u0018\u00010\u0014H\u0016J\b\u0010\u001d\u001a\u00020\u0011H\u0016J\u0018\u0010\u001e\u001a\u00020\u00112\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\nH\u0016J\u0016\u0010\u001f\u001a\u00020 2\f\u0010!\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006H\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006#"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/objects/ObjectListAdapter;", "Landroid/widget/BaseExpandableListAdapter;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "objects", "Lcom/google/common/collect/ImmutableList;", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectDisplayInfo;", "getChild", "i", "", "i2", "getChildId", "", "getChildView", "Landroid/view/View;", "z", "", "view", "viewGroup", "Landroid/view/ViewGroup;", "getChildrenCount", "getData", "getGroup", "getGroupCount", "getGroupId", "getGroupView", "getView", "objectDisplayInfo", "hasStableIds", "isChildSelectable", "setData", "", "immutableList", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ObjectListAdapter extends BaseExpandableListAdapter {
    private static final int HIERARCHY_PADDING_DP = 10;
    private final Context context;
    private ImmutableList<SLObjectDisplayInfo> objects;

    public ObjectListAdapter(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        ImmutableList<SLObjectDisplayInfo> immutableListOf = ImmutableList.of();
        Intrinsics.checkNotNullExpressionValue(immutableListOf, "of(...)");
        this.objects = immutableListOf;
    }

    @Override // android.widget.ExpandableListAdapter
    public SLObjectDisplayInfo getChild(int i, int i2) {
        Object obj = (SLObjectDisplayInfo) this.objects.get(i);
        if (obj instanceof SLObjectDisplayInfo.HasChildrenObjects) {
            return ((SLObjectDisplayInfo.HasChildrenObjects) obj).getChildren().get(i2);
        }
        return null;
    }

    @Override // android.widget.ExpandableListAdapter
    public long getChildId(int i, int i2) {
        SLObjectDisplayInfo child = getChild(i, i2);
        Intrinsics.checkNotNull(child);
        return child.localID;
    }

    @Override // android.widget.ExpandableListAdapter
    public View getChildView(int i, int i2, boolean z, View view, ViewGroup viewGroup) {
        SLObjectDisplayInfo child = getChild(i, i2);
        Intrinsics.checkNotNull(child);
        View view2 = getView(child, view, viewGroup);
        view2.findViewById(R.id.groupIndicatorCollapsed).setVisibility(8);
        view2.findViewById(R.id.groupIndicatorExpanded).setVisibility(4);
        view2.findViewById(R.id.groupIndicatorCollapsed).setOnClickListener(null);
        view2.findViewById(R.id.groupIndicatorExpanded).setOnClickListener(null);
        return view2;
    }

    @Override // android.widget.ExpandableListAdapter
    public int getChildrenCount(int i) {
        Object obj = (SLObjectDisplayInfo) this.objects.get(i);
        if (obj instanceof SLObjectDisplayInfo.HasChildrenObjects) {
            return ((SLObjectDisplayInfo.HasChildrenObjects) obj).getChildren().size();
        }
        return 0;
    }

    public ImmutableList<SLObjectDisplayInfo> getData() {
        return this.objects;
    }

    @Override // android.widget.ExpandableListAdapter
    public SLObjectDisplayInfo getGroup(int i) {
        SLObjectDisplayInfo sLObjectDisplayInfo = this.objects.get(i);
        Intrinsics.checkNotNullExpressionValue(sLObjectDisplayInfo, "get(...)");
        return sLObjectDisplayInfo;
    }

    @Override // android.widget.ExpandableListAdapter
    public int getGroupCount() {
        return this.objects.size();
    }

    @Override // android.widget.ExpandableListAdapter
    public long getGroupId(int i) {
        return getGroup(i).localID;
    }

    @Override // android.widget.ExpandableListAdapter
    public View getGroupView(final int i, boolean z, View view, final ViewGroup viewGroup) {
        View view2 = getView(getGroup(i), view, viewGroup);
        if (getChildrenCount(i) == 0) {
            view2.findViewById(R.id.groupIndicatorCollapsed).setVisibility(4);
            view2.findViewById(R.id.groupIndicatorExpanded).setVisibility(8);
        } else if (!z) {
            view2.findViewById(R.id.groupIndicatorCollapsed).setVisibility(0);
            view2.findViewById(R.id.groupIndicatorExpanded).setVisibility(8);
        } else {
            view2.findViewById(R.id.groupIndicatorCollapsed).setVisibility(8);
            view2.findViewById(R.id.groupIndicatorExpanded).setVisibility(0);
        }
        if (viewGroup instanceof ExpandableListView) {
            View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.objects.ObjectListAdapter$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view3) {
                    ObjectListAdapter.getGroupView$lambda$0(viewGroup, i, view3);
                }
            };
            view2.findViewById(R.id.groupIndicatorCollapsed).setOnClickListener(onClickListener);
            view2.findViewById(R.id.groupIndicatorExpanded).setOnClickListener(onClickListener);
        } else {
            view2.findViewById(R.id.groupIndicatorCollapsed).setOnClickListener(null);
            view2.findViewById(R.id.groupIndicatorExpanded).setOnClickListener(null);
        }
        return view2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void getGroupView$lambda$0(ViewGroup $expandableListView, int $i, View view3) {
        if (view3.getVisibility() == 0) {
            switch (view3.getId()) {
                case R.id.groupIndicatorCollapsed /* com.lumiyaviewer.lumiya.R.id.groupIndicatorCollapsed */:
                    ((ExpandableListView) $expandableListView).expandGroup($i, true);
                    break;
                case R.id.groupIndicatorExpanded /* com.lumiyaviewer.lumiya.R.id.groupIndicatorExpanded */:
                    ((ExpandableListView) $expandableListView).collapseGroup($i);
                    break;
            }
        }
    }

    public View getView(SLObjectDisplayInfo objectDisplayInfo, View view, ViewGroup viewGroup) {
        String str;
        Intrinsics.checkNotNullParameter(objectDisplayInfo, "objectDisplayInfo");
        View viewLocal = view;
        if (viewLocal == null) {
            viewLocal = LayoutInflater.from(this.context).inflate(R.layout.object_list_item, viewGroup, false);
        }
        Intrinsics.checkNotNull(viewLocal);
        viewLocal.findViewById(R.id.object_hierarchy_padding).setLayoutParams(new LinearLayout.LayoutParams((int) (TypedValue.applyDimension(1, 10.0f, this.context.getResources().getDisplayMetrics()) * objectDisplayInfo.hierarchyLevel), -1));
        viewLocal.findViewById(R.id.avatarIconView).setVisibility(objectDisplayInfo instanceof SLAvatarObjectDisplayInfo ? 0 : 8);
        if (objectDisplayInfo.name != null) {
            ((TextView) viewLocal.findViewById(R.id.objectNameTextView)).setText(objectDisplayInfo.name);
        } else {
            ((TextView) viewLocal.findViewById(R.id.objectNameTextView)).setText(R.string.object_name_loading);
        }
        TextView textView = (TextView) viewLocal.findViewById(R.id.objectDistanceTextView);
        if (Float.isNaN(objectDisplayInfo.distance)) {
            str = null;
        } else {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str2 = String.format("%d m", Arrays.copyOf(new Object[]{Integer.valueOf(Math.round(objectDisplayInfo.distance))}, 1));
            Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            str = str2;
        }
        textView.setText(str);
        if (objectDisplayInfo instanceof SLPrimObjectDisplayInfo) {
            viewLocal.findViewById(R.id.touchIconView).setVisibility(((SLPrimObjectDisplayInfo) objectDisplayInfo).touchable ? 0 : 4);
            viewLocal.findViewById(R.id.payIconView).setVisibility(((SLPrimObjectDisplayInfo) objectDisplayInfo).payable ? 0 : 4);
        } else {
            viewLocal.findViewById(R.id.touchIconView).setVisibility(4);
            viewLocal.findViewById(R.id.payIconView).setVisibility(4);
        }
        return viewLocal;
    }

    @Override // android.widget.ExpandableListAdapter
    public boolean hasStableIds() {
        return true;
    }

    @Override // android.widget.ExpandableListAdapter
    public boolean isChildSelectable(int i, int i2) {
        return true;
    }

    public void setData(ImmutableList<SLObjectDisplayInfo> immutableList) {
        Intrinsics.checkNotNullParameter(immutableList, "immutableList");
        this.objects = immutableList;
        notifyDataSetChanged();
    }
}
