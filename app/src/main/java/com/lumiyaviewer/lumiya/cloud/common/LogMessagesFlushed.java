package com.lumiyaviewer.lumiya.cloud.common;

import android.os.Bundle;
import com.google.common.collect.ImmutableList;
import com.google.common.primitives.Longs;
import java.util.Arrays;
import java.util.Collection;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogMessagesFlushed.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u001e\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u001d\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\b¢\u0006\u0002\u0010\nJ\b\u0010\u000e\u001a\u00020\u0003H\u0016R\u0010\u0010\u000b\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\b\u0012\u0004\u0012\u00020\t0\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/LogMessagesFlushed;", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "uuid", "Ljava/util/UUID;", "collection", "", "", "(Ljava/util/UUID;Ljava/util/Collection;)V", "agentUUID", "messageIDs", "Lcom/google/common/collect/ImmutableList;", "toBundle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LogMessagesFlushed implements Bundleable {
    public final UUID agentUUID;
    public final ImmutableList<Long> messageIDs;

    public LogMessagesFlushed(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        UUID uuidFromString = UUID.fromString(bundle.getString("agentUUID"));
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        this.agentUUID = uuidFromString;
        long[] longArray = bundle.getLongArray("messageIDs");
        longArray = longArray == null ? new long[0] : longArray;
        ImmutableList<Long> immutableListCopyOf = ImmutableList.copyOf((Collection) Longs.asList(Arrays.copyOf(longArray, longArray.length)));
        Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
        this.messageIDs = immutableListCopyOf;
    }

    public LogMessagesFlushed(UUID uuid, Collection<Long> collection) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(collection, "collection");
        this.agentUUID = uuid;
        ImmutableList<Long> immutableListCopyOf = ImmutableList.copyOf((Collection) collection);
        Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
        this.messageIDs = immutableListCopyOf;
    }

    @Override // com.lumiyaviewer.lumiya.cloud.common.Bundleable
    public Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u240 = new Bundle();
        $this$toBundle_u24lambda_u240.putString("agentUUID", this.agentUUID.toString());
        $this$toBundle_u24lambda_u240.putLongArray("messageIDs", Longs.toArray(this.messageIDs));
        return $this$toBundle_u24lambda_u240;
    }
}
