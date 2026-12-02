package com.lumiyaviewer.lumiya.ui.search;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.lumiyaviewer.lumiya.dao.SearchGridResult;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.modules.search.SearchGridQuery;
import com.lumiyaviewer.lumiya.slproto.users.ChatterID;
import com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever;
import com.lumiyaviewer.lumiya.ui.chat.ChatterPicView;
import de.greenrobot.dao.query.LazyList;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SearchGridAdapter.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u000b\b\u0010\u0018\u0000 $2\b\u0012\u0004\u0012\u00020\u00020\u0001:\u0004$%&'B\u001f\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\b\u0010\u0013\u001a\u00020\u0012H\u0016J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0012H\u0016J\u0010\u0010\u0017\u001a\u00020\u00122\u0006\u0010\u0016\u001a\u00020\u0012H\u0016J\u0018\u0010\u0018\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u00022\u0006\u0010\u0016\u001a\u00020\u0012H\u0016J\u0018\u0010\u001b\u001a\u00020\u00022\u0006\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u0012H\u0016J\u0010\u0010\u001f\u001a\u00020\u00192\u0006\u0010\u001a\u001a\u00020\u0002H\u0016J\u0016\u0010 \u001a\u00020\u00192\f\u0010!\u001a\b\u0012\u0004\u0012\u00020\f0\u000bH\u0016J\u0010\u0010\"\u001a\u00020\u00192\u0006\u0010#\u001a\u00020\u0010H\u0016R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\n\u0012\u0004\u0012\u00020\f\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter;", "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "context", "Landroid/content/Context;", "agentUUID", "Ljava/util/UUID;", "onSearchResultClickListener", "Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter$OnSearchResultClickListener;", "(Landroid/content/Context;Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter$OnSearchResultClickListener;)V", "data", "Lde/greenrobot/dao/query/LazyList;", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResult;", "inflater", "Landroid/view/LayoutInflater;", "isLoading", "", "skeletonCount", "", "getItemCount", "getItemId", "", "position", "getItemViewType", "onBindViewHolder", "", "holder", "onCreateViewHolder", "parent", "Landroid/view/ViewGroup;", "viewType", "onViewRecycled", "setData", "lazyList", "setLoading", "loading", "Companion", "OnSearchResultClickListener", "SearchViewHolder", "SkeletonViewHolder", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SearchGridAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    public static final int VIEW_TYPE_ITEM = 0;
    public static final int VIEW_TYPE_SKELETON = 1;
    private final UUID agentUUID;
    private final Context context;
    private LazyList<SearchGridResult> data;
    private final LayoutInflater inflater;
    private boolean isLoading;
    private final OnSearchResultClickListener onSearchResultClickListener;
    private int skeletonCount;

    /* JADX INFO: compiled from: SearchGridAdapter.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b`\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter$OnSearchResultClickListener;", "", "onSearchResultClicked", "", "searchGridResult", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResult;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnSearchResultClickListener {
        void onSearchResultClicked(SearchGridResult searchGridResult);
    }

    public SearchGridAdapter(Context context, UUID agentUUID, OnSearchResultClickListener onSearchResultClickListener) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(agentUUID, "agentUUID");
        this.context = context;
        this.agentUUID = agentUUID;
        this.onSearchResultClickListener = onSearchResultClickListener;
        LayoutInflater layoutInflaterFrom = LayoutInflater.from(this.context);
        Intrinsics.checkNotNullExpressionValue(layoutInflaterFrom, "from(...)");
        this.inflater = layoutInflaterFrom;
        this.skeletonCount = 6;
        setHasStableIds(true);
    }

    public void setLoading(boolean loading) {
        if (this.isLoading != loading) {
            this.isLoading = loading;
            notifyDataSetChanged();
        }
    }

    /* JADX INFO: compiled from: SearchGridAdapter.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\b\u0080\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u000f\u001a\u00020\u0010R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\t\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\bR\u0011\u0010\u000b\u001a\u00020\f¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter$SkeletonViewHolder;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "view", "Landroid/view/View;", "(Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter;Landroid/view/View;)V", "resultItemName", "Landroid/widget/TextView;", "getResultItemName", "()Landroid/widget/TextView;", "resultMemberCount", "getResultMemberCount", "userPicView", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "getUserPicView", "()Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "bindSkeleton", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class SkeletonViewHolder extends RecyclerView.ViewHolder {
        private final TextView resultItemName;
        private final TextView resultMemberCount;
        final /* synthetic */ SearchGridAdapter this$0;
        private final ChatterPicView userPicView;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SkeletonViewHolder(SearchGridAdapter this$0, View view) {
            super(view);
            Intrinsics.checkNotNullParameter(view, "view");
            this.this$0 = this$0;
            View viewFindViewById = view.findViewById(R.id.result_item_name);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.resultItemName = (TextView) viewFindViewById;
            View viewFindViewById2 = view.findViewById(R.id.result_member_count);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.resultMemberCount = (TextView) viewFindViewById2;
            View viewFindViewById3 = view.findViewById(R.id.userPicView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            this.userPicView = (ChatterPicView) viewFindViewById3;
        }

        public final TextView getResultItemName() {
            return this.resultItemName;
        }

        public final TextView getResultMemberCount() {
            return this.resultMemberCount;
        }

        public final ChatterPicView getUserPicView() {
            return this.userPicView;
        }

        public final void bindSkeleton() {
            this.resultItemName.setText("░░░░░░░░░░░░");
            this.resultItemName.setAlpha(0.4f);
            this.resultMemberCount.setVisibility(8);
            this.userPicView.setVisibility(0);
            this.userPicView.setAlpha(0.3f);
        }
    }

    /* JADX INFO: compiled from: SearchGridAdapter.kt */
    @Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u0080\u0004\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u0003B\r\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0015\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u000f\u001a\u00020\u0010H\u0001¢\u0006\u0002\b\u0017J\u0010\u0010\u0018\u001a\u00020\u00162\u0006\u0010\u0007\u001a\u00020\bH\u0016J\u0010\u0010\u0019\u001a\u00020\u00162\u0006\u0010\u0004\u001a\u00020\u0005H\u0016J\r\u0010\u001a\u001a\u00020\u0016H\u0000¢\u0006\u0002\b\u001bR\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\t\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\r\u001a\u00020\n¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\fR\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\u0011\u001a\u00020\u0012¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter$SearchViewHolder;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "Landroid/view/View$OnClickListener;", "view", "Landroid/view/View;", "(Lcom/lumiyaviewer/lumiya/ui/search/SearchGridAdapter;Landroid/view/View;)V", "chatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "resultItemName", "Landroid/widget/TextView;", "getResultItemName", "()Landroid/widget/TextView;", "resultMemberCount", "getResultMemberCount", "searchGridResult", "Lcom/lumiyaviewer/lumiya/dao/SearchGridResult;", "userPicView", "Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "getUserPicView", "()Lcom/lumiyaviewer/lumiya/ui/chat/ChatterPicView;", "bindToData", "", "bindToData$app_debug", "onChatterNameUpdated", "onClick", "onRecycled", "onRecycled$app_debug", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class SearchViewHolder extends RecyclerView.ViewHolder implements ChatterNameRetriever.OnChatterNameUpdated, View.OnClickListener {
        private ChatterNameRetriever chatterNameRetriever;
        private final TextView resultItemName;
        private final TextView resultMemberCount;
        private SearchGridResult searchGridResult;
        final /* synthetic */ SearchGridAdapter this$0;
        private final ChatterPicView userPicView;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public SearchViewHolder(SearchGridAdapter this$0, View view) {
            super(view);
            Intrinsics.checkNotNullParameter(view, "view");
            this.this$0 = this$0;
            View viewFindViewById = view.findViewById(R.id.result_item_name);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById, "findViewById(...)");
            this.resultItemName = (TextView) viewFindViewById;
            View viewFindViewById2 = view.findViewById(R.id.result_member_count);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById2, "findViewById(...)");
            this.resultMemberCount = (TextView) viewFindViewById2;
            View viewFindViewById3 = view.findViewById(R.id.userPicView);
            Intrinsics.checkNotNullExpressionValue(viewFindViewById3, "findViewById(...)");
            this.userPicView = (ChatterPicView) viewFindViewById3;
            view.setOnClickListener(this);
        }

        public final TextView getResultItemName() {
            return this.resultItemName;
        }

        public final TextView getResultMemberCount() {
            return this.resultMemberCount;
        }

        public final ChatterPicView getUserPicView() {
            return this.userPicView;
        }

        public final void bindToData$app_debug(SearchGridResult searchGridResult) {
            Intrinsics.checkNotNullParameter(searchGridResult, "searchGridResult");
            this.resultItemName.setAlpha(1.0f);
            this.userPicView.setAlpha(1.0f);
            this.searchGridResult = searchGridResult;
            String itemName = searchGridResult.getItemName();
            this.resultItemName.setText(itemName);
            if (searchGridResult.getItemType() == SearchGridQuery.SearchType.Groups.ordinal()) {
                Integer memberCount = searchGridResult.getMemberCount();
                this.resultMemberCount.setVisibility(0);
                this.resultMemberCount.setText(String.valueOf(memberCount != null ? memberCount.intValue() : 0));
            } else {
                this.resultMemberCount.setVisibility(8);
            }
            ChatterNameRetriever chatterNameRetriever = this.chatterNameRetriever;
            if (chatterNameRetriever != null) {
                chatterNameRetriever.dispose();
            }
            this.chatterNameRetriever = null;
            UUID itemUUID = searchGridResult.getItemUUID();
            if (itemUUID != null) {
                if (searchGridResult.getItemType() == SearchGridQuery.SearchType.Groups.ordinal()) {
                    this.userPicView.setChatterID(ChatterID.INSTANCE.getGroupChatterID(this.this$0.agentUUID, itemUUID), itemName);
                    this.userPicView.setVisibility(0);
                    return;
                } else {
                    if (searchGridResult.getItemType() == SearchGridQuery.SearchType.People.ordinal()) {
                        ChatterID.ChatterIDUser userChatterID = ChatterID.INSTANCE.getUserChatterID(this.this$0.agentUUID, itemUUID);
                        this.userPicView.setChatterID(userChatterID, itemName);
                        this.userPicView.setVisibility(0);
                        ChatterNameRetriever retriever = new ChatterNameRetriever(userChatterID, this, UIThreadExecutor.INSTANCE.getInstance(), false);
                        this.chatterNameRetriever = retriever;
                        retriever.subscribe();
                        return;
                    }
                    this.userPicView.setVisibility(8);
                    return;
                }
            }
            this.userPicView.setVisibility(8);
        }

        @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
        public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
            String resolvedName;
            Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
            if (Intrinsics.areEqual(chatterNameRetriever, this.chatterNameRetriever) && (resolvedName = chatterNameRetriever.getResolvedName()) != null) {
                this.resultItemName.setText(resolvedName);
            }
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            OnSearchResultClickListener onSearchResultClickListener;
            Intrinsics.checkNotNullParameter(view, "view");
            SearchGridResult result = this.searchGridResult;
            if (result != null && (onSearchResultClickListener = this.this$0.onSearchResultClickListener) != null) {
                onSearchResultClickListener.onSearchResultClicked(result);
            }
        }

        public final void onRecycled$app_debug() {
            this.userPicView.setChatterID(null, null);
            ChatterNameRetriever chatterNameRetriever = this.chatterNameRetriever;
            if (chatterNameRetriever != null) {
                chatterNameRetriever.dispose();
            }
            this.chatterNameRetriever = null;
            this.searchGridResult = null;
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        if (this.isLoading) {
            return this.skeletonCount;
        }
        LazyList<SearchGridResult> lazyList = this.data;
        if (lazyList != null) {
            return lazyList.size();
        }
        return 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int position) {
        return this.isLoading ? 1 : 0;
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public long getItemId(int position) {
        Long id;
        if (this.isLoading) {
            return (-100) - ((long) position);
        }
        LazyList<SearchGridResult> lazyList = this.data;
        if (lazyList == null || position < 0 || position >= lazyList.size() || (id = lazyList.get(position).getId()) == null) {
            return -1L;
        }
        return id.longValue();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        if (holder instanceof SkeletonViewHolder) {
            ((SkeletonViewHolder) holder).bindSkeleton();
            return;
        }
        LazyList<SearchGridResult> lazyList = this.data;
        if (lazyList == null || position < 0 || position >= lazyList.size()) {
            return;
        }
        SearchGridResult searchGridResult = lazyList.get(position);
        Intrinsics.checkNotNullExpressionValue(searchGridResult, "get(...)");
        ((SearchViewHolder) holder).bindToData$app_debug(searchGridResult);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        if (viewType == 1) {
            View view = this.inflater.inflate(R.layout.search_result_item, parent, false);
            Intrinsics.checkNotNull(view);
            return new SkeletonViewHolder(this, view);
        }
        View viewInflate = this.inflater.inflate(R.layout.search_result_item, parent, false);
        Intrinsics.checkNotNullExpressionValue(viewInflate, "inflate(...)");
        return new SearchViewHolder(this, viewInflate);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onViewRecycled(RecyclerView.ViewHolder holder) {
        Intrinsics.checkNotNullParameter(holder, "holder");
        if (holder instanceof SearchViewHolder) {
            ((SearchViewHolder) holder).onRecycled$app_debug();
        }
    }

    public void setData(LazyList<SearchGridResult> lazyList) {
        Intrinsics.checkNotNullParameter(lazyList, "lazyList");
        this.isLoading = false;
        this.data = lazyList;
        notifyDataSetChanged();
    }
}
