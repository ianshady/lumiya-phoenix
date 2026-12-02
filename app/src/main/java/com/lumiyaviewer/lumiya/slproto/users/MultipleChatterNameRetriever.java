package com.lumiyaviewer.lumiya.slproto.users;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MultipleChatterNameRetriever.kt */
/* JADX INFO: loaded from: classes13.dex */
@Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\"\n\u0002\b\u0002\b\u0016\u0018\u00002\u00020\u0001:\u0001\u0019B!\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u0011\u001a\u0004\u0018\u00010\u00122\u0006\u0010\u0002\u001a\u00020\u0003J\u0006\u0010\u0013\u001a\u00020\u0014J\u0010\u0010\u0004\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0010H\u0016J\u0014\u0010\u0016\u001a\u00020\u00142\f\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00030\u0018R\u000e\u0010\t\u001a\u00020\u0003X\u0082.¢\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\n\u001a\n\u0012\u0004\u0012\u00020\u0005\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u001a\u0010\u000e\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00100\u000fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001a"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/MultipleChatterNameRetriever;", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever$OnChatterNameUpdated;", "uuid", "Ljava/util/UUID;", "onChatterNameUpdated", "Lcom/lumiyaviewer/lumiya/slproto/users/MultipleChatterNameRetriever$OnChatterNameUpdated;", "executor", "Ljava/util/concurrent/Executor;", "(Ljava/util/UUID;Lcom/lumiyaviewer/lumiya/slproto/users/MultipleChatterNameRetriever$OnChatterNameUpdated;Ljava/util/concurrent/Executor;)V", "agentUUID", "listener", "Ljava/lang/ref/WeakReference;", "lock", "", "retrievers", "", "Lcom/lumiyaviewer/lumiya/slproto/users/ChatterNameRetriever;", "addChatter", "", "clearChatters", "", "chatterNameRetriever", "retainChatters", "set", "", "OnChatterNameUpdated", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MultipleChatterNameRetriever implements ChatterNameRetriever.OnChatterNameUpdated {
    private UUID agentUUID;
    private Executor executor;
    private WeakReference<OnChatterNameUpdated> listener;
    private Object lock;
    private Map<UUID, ChatterNameRetriever> retrievers;

    /* JADX INFO: compiled from: MultipleChatterNameRetriever.kt */
    @Metadata(d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bæ\u0080\u0001\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/users/MultipleChatterNameRetriever$OnChatterNameUpdated;", "", "onChatterNameUpdated", "", "multipleChatterNameRetriever", "Lcom/lumiyaviewer/lumiya/slproto/users/MultipleChatterNameRetriever;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public interface OnChatterNameUpdated {
        void onChatterNameUpdated(MultipleChatterNameRetriever multipleChatterNameRetriever);
    }

    public MultipleChatterNameRetriever(UUID uuid, OnChatterNameUpdated onChatterNameUpdated, Executor executor) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(onChatterNameUpdated, "onChatterNameUpdated");
        this.lock = new Object();
        this.retrievers = new HashMap();
        this.agentUUID = uuid;
        this.listener = new WeakReference<>(onChatterNameUpdated);
        this.executor = executor;
    }

    public final String addChatter(UUID uuid) {
        Object chatterNameRetriever;
        Object put;
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        synchronized (this.lock) {
            chatterNameRetriever = this.retrievers.get(uuid);
            Unit unit = Unit.INSTANCE;
        }
        if (chatterNameRetriever != null) {
            return ((ChatterNameRetriever) chatterNameRetriever).getResolvedName();
        }
        ChatterID.Companion companion = ChatterID.INSTANCE;
        UUID uuid2 = this.agentUUID;
        if (uuid2 == null) {
            Intrinsics.throwUninitializedPropertyAccessException("agentUUID");
            uuid2 = null;
        }
        ChatterNameRetriever chatterNameRetriever2 = new ChatterNameRetriever(companion.getUserChatterID(uuid2, uuid), this, this.executor, false, 8, null);
        synchronized (this.lock) {
            put = this.retrievers.put(uuid, chatterNameRetriever2);
            Unit unit2 = Unit.INSTANCE;
        }
        if (put != null) {
            ((ChatterNameRetriever) put).dispose();
        }
        return chatterNameRetriever2.getResolvedName();
    }

    public final void clearChatters() {
        HashSet<ChatterNameRetriever> hashSet = null;
        synchronized (this.lock) {
            Iterator<Map.Entry<UUID, ChatterNameRetriever>> it = this.retrievers.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, ChatterNameRetriever> next = it.next();
                if (hashSet == null) {
                    hashSet = new HashSet();
                }
                hashSet.add(next.getValue());
                it.remove();
            }
            Unit unit = Unit.INSTANCE;
        }
        if (hashSet != null) {
            for (ChatterNameRetriever retriever : hashSet) {
                retriever.dispose();
            }
        }
    }

    @Override // com.lumiyaviewer.lumiya.slproto.users.ChatterNameRetriever.OnChatterNameUpdated
    public void onChatterNameUpdated(ChatterNameRetriever chatterNameRetriever) {
        Intrinsics.checkNotNullParameter(chatterNameRetriever, "chatterNameRetriever");
        WeakReference<OnChatterNameUpdated> weakReference = this.listener;
        OnChatterNameUpdated onChatterNameUpdated = weakReference != null ? weakReference.get() : null;
        if (onChatterNameUpdated != null) {
            onChatterNameUpdated.onChatterNameUpdated(this);
        }
    }

    public final void retainChatters(Set<UUID> set) {
        Intrinsics.checkNotNullParameter(set, "set");
        HashSet<ChatterNameRetriever> hashSet = null;
        synchronized (this.lock) {
            Iterator<Map.Entry<UUID, ChatterNameRetriever>> it = this.retrievers.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry<UUID, ChatterNameRetriever> next = it.next();
                if (!set.contains(next.getKey())) {
                    if (hashSet == null) {
                        hashSet = new HashSet();
                    }
                    hashSet.add(next.getValue());
                    it.remove();
                }
            }
            Unit unit = Unit.INSTANCE;
        }
        if (hashSet != null) {
            for (ChatterNameRetriever retriever : hashSet) {
                retriever.dispose();
            }
        }
    }
}
