package com.lumiyaviewer.lumiya.ui.common;

import android.view.ViewGroup;
import androidx.exifinterface.media.ExifInterface;
import androidx.recyclerview.widget.RecyclerView;
import com.google.common.base.Optional;
import com.lumiyaviewer.lumiya.react.UIThreadExecutor;
import com.lumiyaviewer.lumiya.slproto.users.manager.SubscribableList;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.collections.AbstractMutableList;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: RecyclerSubscribableListAdapter.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\n\b&\u0018\u0000*\u0004\b\u0000\u0010\u00012\b\u0012\u0004\u0012\u00020\u00030\u0002:\u0001\u001bB\u0013\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00028\u00000\u0005¢\u0006\u0002\u0010\u0006J\u001d\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00032\u0006\u0010\f\u001a\u00028\u0000H$¢\u0006\u0002\u0010\rJ\u0018\u0010\u000e\u001a\u00020\u00032\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012H$J\b\u0010\u0013\u001a\u00020\u0012H\u0016J\u0010\u0010\u0014\u001a\u00020\u00122\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0017\u0010\u0015\u001a\u0004\u0018\u00018\u00002\u0006\u0010\u0011\u001a\u00020\u0012H\u0016¢\u0006\u0002\u0010\u0016J\u0015\u0010\u0017\u001a\u00020\u00122\u0006\u0010\f\u001a\u00028\u0000H$¢\u0006\u0002\u0010\u0018J\u0018\u0010\u0019\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\u00032\u0006\u0010\u0011\u001a\u00020\u0012H\u0016J\u0018\u0010\u001a\u001a\u00020\u00032\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u0012H\u0016R\u001e\u0010\u0007\u001a\u0012\u0012\u0004\u0012\u00028\u00000\bR\b\u0012\u0004\u0012\u00028\u00000\u0000X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001c"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/RecyclerSubscribableListAdapter;", ExifInterface.GPS_DIRECTION_TRUE, "Landroidx/recyclerview/widget/RecyclerView$Adapter;", "Landroidx/recyclerview/widget/RecyclerView$ViewHolder;", "subscribableList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SubscribableList;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/SubscribableList;)V", "localItemList", "Lcom/lumiyaviewer/lumiya/ui/common/RecyclerSubscribableListAdapter$LocalItemList;", "bindObjectViewHolder", "", "viewHolder", "t", "(Landroidx/recyclerview/widget/RecyclerView$ViewHolder;Ljava/lang/Object;)V", "createObjectViewHolder", "viewGroup", "Landroid/view/ViewGroup;", "i", "", "getItemCount", "getItemViewType", "getObject", "(I)Ljava/lang/Object;", "getObjectViewType", "(Ljava/lang/Object;)I", "onBindViewHolder", "onCreateViewHolder", "LocalItemList", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class RecyclerSubscribableListAdapter<T> extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private final RecyclerSubscribableListAdapter<T>.LocalItemList<T> localItemList;

    protected abstract void bindObjectViewHolder(RecyclerView.ViewHolder viewHolder, T t);

    protected abstract RecyclerView.ViewHolder createObjectViewHolder(ViewGroup viewGroup, int i);

    protected abstract int getObjectViewType(T t);

    public RecyclerSubscribableListAdapter(SubscribableList<T> subscribableList) {
        Intrinsics.checkNotNullParameter(subscribableList, "subscribableList");
        Optional optionalOf = Optional.of(UIThreadExecutor.INSTANCE.getInstance());
        Intrinsics.checkNotNullExpressionValue(optionalOf, "of(...)");
        this.localItemList = new LocalItemList<>(this, subscribableList, optionalOf);
    }

    /* JADX INFO: compiled from: RecyclerSubscribableListAdapter.kt */
    @Metadata(d1 = {"\u00004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\n\b\u0082\u0004\u0018\u0000*\u0004\b\u0001\u0010\u00012\b\u0012\u0004\u0012\u0002H\u00010\u0002B!\u0012\f\u0010\u0003\u001a\b\u0012\u0004\u0012\u00028\u00010\u0004\u0012\f\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006¢\u0006\u0002\u0010\bJ\u001d\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00028\u0001H\u0016¢\u0006\u0002\u0010\u0013J\b\u0010\u0014\u001a\u00020\u0010H\u0016J\u0016\u0010\u0015\u001a\u00028\u00012\u0006\u0010\u0011\u001a\u00020\fH\u0096\u0002¢\u0006\u0002\u0010\u0016J\u0015\u0010\u0017\u001a\u00028\u00012\u0006\u0010\u0011\u001a\u00020\fH\u0016¢\u0006\u0002\u0010\u0016J\u001e\u0010\u0018\u001a\u00028\u00012\u0006\u0010\u0011\u001a\u00020\f2\u0006\u0010\u0012\u001a\u00028\u0001H\u0096\u0002¢\u0006\u0002\u0010\u0019R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00028\u00010\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\u00020\f8VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\r\u0010\u000e¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/RecyclerSubscribableListAdapter$LocalItemList;", ExifInterface.GPS_DIRECTION_TRUE, "Lkotlin/collections/AbstractMutableList;", "subscribableList", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/SubscribableList;", "optional", "Lcom/google/common/base/Optional;", "Ljava/util/concurrent/Executor;", "(Lcom/lumiyaviewer/lumiya/ui/common/RecyclerSubscribableListAdapter;Lcom/lumiyaviewer/lumiya/slproto/users/manager/SubscribableList;Lcom/google/common/base/Optional;)V", "backingList", "", "size", "", "getSize", "()I", "add", "", "i", "t", "(ILjava/lang/Object;)V", "clear", "get", "(I)Ljava/lang/Object;", "removeAt", "set", "(ILjava/lang/Object;)Ljava/lang/Object;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class LocalItemList<T> extends AbstractMutableList<T> {
        private final List<T> backingList;
        final /* synthetic */ RecyclerSubscribableListAdapter<T> this$0;

        public LocalItemList(RecyclerSubscribableListAdapter this$0, SubscribableList<T> subscribableList, Optional<Executor> optional) {
            Intrinsics.checkNotNullParameter(subscribableList, "subscribableList");
            Intrinsics.checkNotNullParameter(optional, "optional");
            this.this$0 = this$0;
            this.backingList = new ArrayList();
            this.backingList.addAll(subscribableList.addSubscription(this, optional));
        }

        @Override // kotlin.collections.AbstractMutableList, java.util.AbstractList, java.util.List
        public void add(int i, T t) {
            this.backingList.add(i, t);
            this.this$0.notifyItemInserted(i);
        }

        @Override // java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
        public void clear() {
            this.backingList.clear();
            this.this$0.notifyDataSetChanged();
        }

        @Override // java.util.AbstractList, java.util.List
        public T get(int i) {
            return this.backingList.get(i);
        }

        @Override // kotlin.collections.AbstractMutableList
        public T removeAt(int i) {
            T tRemove = this.backingList.remove(i);
            this.this$0.notifyItemRemoved(i);
            return tRemove;
        }

        @Override // kotlin.collections.AbstractMutableList, java.util.AbstractList, java.util.List
        public T set(int i, T t) {
            T t2 = this.backingList.set(i, t);
            this.this$0.notifyItemChanged(i);
            return t2;
        }

        @Override // kotlin.collections.AbstractMutableList
        public int getSize() {
            return this.backingList.size();
        }
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.localItemList.size();
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public int getItemViewType(int i) {
        return getObjectViewType(this.localItemList.get(i));
    }

    public T getObject(int i) {
        if (i < 0 || i >= this.localItemList.size()) {
            return null;
        }
        return this.localItemList.get(i);
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int i) {
        Intrinsics.checkNotNullParameter(viewHolder, "viewHolder");
        bindObjectViewHolder(viewHolder, this.localItemList.get(i));
    }

    @Override // androidx.recyclerview.widget.RecyclerView.Adapter
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        Intrinsics.checkNotNullParameter(viewGroup, "viewGroup");
        return createObjectViewHolder(viewGroup, i);
    }
}
