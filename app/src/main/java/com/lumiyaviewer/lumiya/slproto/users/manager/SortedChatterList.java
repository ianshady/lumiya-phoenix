package com.lumiyaviewer.lumiya.slproto.users.manager;

import com.google.common.collect.ImmutableList;
import com.lumiyaviewer.lumiya.Debug;
import java.util.Collection;
import java.util.Comparator;
import java.util.SortedSet;
import java.util.TreeSet;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SortedChatterList.kt */
/* JADX INFO: loaded from: classes11.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0006\b\u0017\u0018\u00002\u00020\u0001B!\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0010\u0010\u0004\u001a\f\u0012\u0006\b\u0000\u0012\u00020\u0006\u0018\u00010\u0005¢\u0006\u0002\u0010\u0007J\u000e\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0006J\f\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00060\rJ\u000e\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0006J\u0016\u0010\u0013\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00062\u0006\u0010\u0014\u001a\u00020\u0006R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00060\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0003X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\n\u0012\u0004\u0012\u00020\u0006\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/manager/SortedChatterList;", "", "onListUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;", "comparator", "Ljava/util/Comparator;", "Lcom/lumiyaviewer/lumiya/slproto/users/manager/ChatterDisplayData;", "(Lcom/lumiyaviewer/lumiya/slproto/users/manager/OnListUpdated;Ljava/util/Comparator;)V", "chatters", "Ljava/util/SortedSet;", "lock", "onListUpdatedListener", "sortedList", "Lcom/google/common/collect/ImmutableList;", "addChatter", "", "chatterDisplayData", "getChatterList", "removeChatter", "replaceChatter", "chatterDisplayData2", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SortedChatterList {
    private SortedSet<ChatterDisplayData> chatters;
    private Object lock;
    private OnListUpdated onListUpdatedListener;
    private ImmutableList<ChatterDisplayData> sortedList;

    public SortedChatterList(OnListUpdated onListUpdated, Comparator<? super ChatterDisplayData> comparator) {
        Intrinsics.checkNotNullParameter(onListUpdated, "onListUpdated");
        this.lock = new Object();
        this.chatters = new TreeSet(comparator);
        this.onListUpdatedListener = onListUpdated;
    }

    public final void addChatter(ChatterDisplayData chatterDisplayData) {
        boolean add;
        Intrinsics.checkNotNullParameter(chatterDisplayData, "chatterDisplayData");
        synchronized (this.lock) {
            add = this.chatters.add(chatterDisplayData);
            Debug.Printf("FriendList: added chatter data %s, needUpdate %s, count %d", chatterDisplayData.displayName, String.valueOf(add), Integer.valueOf(this.chatters.size()));
            if (this.sortedList != null) {
                Debug.Printf("FriendList: dropping instance because of addChatter", new Object[0]);
            }
            this.sortedList = null;
            Unit unit = Unit.INSTANCE;
        }
        if (!add) {
            return;
        }
        this.onListUpdatedListener.onListUpdated();
    }

    public final ImmutableList<ChatterDisplayData> getChatterList() {
        ImmutableList<ChatterDisplayData> immutableList;
        synchronized (this.lock) {
            if (this.sortedList == null) {
                Debug.Printf("FriendList: creating new list instance", new Object[0]);
                this.sortedList = ImmutableList.copyOf((Collection) this.chatters);
            }
            immutableList = this.sortedList;
            Intrinsics.checkNotNull(immutableList);
        }
        return immutableList;
    }

    public final void removeChatter(ChatterDisplayData chatterDisplayData) {
        boolean remove;
        Intrinsics.checkNotNullParameter(chatterDisplayData, "chatterDisplayData");
        synchronized (this.lock) {
            remove = this.chatters.remove(chatterDisplayData);
            if (this.sortedList != null) {
                Debug.Printf("FriendList: dropping instance because of removeChatter", new Object[0]);
            }
            this.sortedList = null;
            Unit unit = Unit.INSTANCE;
        }
        if (!remove) {
            return;
        }
        this.onListUpdatedListener.onListUpdated();
    }

    public final void replaceChatter(ChatterDisplayData chatterDisplayData, ChatterDisplayData chatterDisplayData2) {
        Intrinsics.checkNotNullParameter(chatterDisplayData, "chatterDisplayData");
        Intrinsics.checkNotNullParameter(chatterDisplayData2, "chatterDisplayData2");
        boolean z = false;
        synchronized (this.lock) {
            if (this.chatters.remove(chatterDisplayData)) {
                z = true;
                this.chatters.add(chatterDisplayData2);
            }
            if (this.sortedList != null) {
                Debug.Printf("FriendList: dropping instance because of replaceChatter", new Object[0]);
            }
            this.sortedList = null;
            Unit unit = Unit.INSTANCE;
        }
        if (!z) {
            return;
        }
        this.onListUpdatedListener.onListUpdated();
    }
}
