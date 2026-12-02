package com.lumiyaviewer.lumiya.cloud.common;

import android.os.Bundle;
import androidx.core.os.BundleCompat;
import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LogMessageBatch.kt */
/* JADX INFO: loaded from: classes10.dex */
@Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B-\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\f\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\n\u0012\u0006\u0010\f\u001a\u00020\r¢\u0006\u0002\u0010\u000eJ\b\u0010\u0012\u001a\u00020\u0003H\u0016R\u0010\u0010\u0007\u001a\u00020\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u00020\r8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00118\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/cloud/common/LogMessageBatch;", "Lcom/lumiyaviewer/lumiya/cloud/common/Bundleable;", "bundle", "Landroid/os/Bundle;", "(Landroid/os/Bundle;)V", "uuid", "Ljava/util/UUID;", "agentName", "", "list", "", "Lcom/lumiyaviewer/lumiya/cloud/common/LogChatMessage;", "lastMessageID", "", "(Ljava/util/UUID;Ljava/lang/String;Ljava/util/List;J)V", "agentUUID", "messages", "Lcom/google/common/collect/ImmutableList;", "toBundle", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LogMessageBatch implements Bundleable {
    public final String agentName;
    public final UUID agentUUID;
    public final long lastMessageID;
    public final ImmutableList<LogChatMessage> messages;

    public LogMessageBatch(Bundle bundle) {
        Intrinsics.checkNotNullParameter(bundle, "bundle");
        UUID uuidFromString = UUID.fromString(bundle.getString("agentUUID"));
        Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
        this.agentUUID = uuidFromString;
        String string = bundle.getString("agentName");
        Intrinsics.checkNotNull(string);
        this.agentName = string;
        this.lastMessageID = bundle.getLong("lastMessageID");
        Object[] parcelableArray = BundleCompat.getParcelableArray(bundle, "messages", Bundle.class);
        ImmutableList.Builder builder = ImmutableList.builder();
        if (parcelableArray != null) {
            for (Object element$iv : parcelableArray) {
                if (element$iv instanceof Bundle) {
                    builder.add(new LogChatMessage((Bundle) element$iv));
                }
            }
        }
        ImmutableList<LogChatMessage> immutableListBuild = builder.build();
        Intrinsics.checkNotNullExpressionValue(immutableListBuild, "build(...)");
        this.messages = immutableListBuild;
    }

    public LogMessageBatch(UUID uuid, String agentName, List<LogChatMessage> list, long lastMessageID) {
        Intrinsics.checkNotNullParameter(uuid, "uuid");
        Intrinsics.checkNotNullParameter(agentName, "agentName");
        Intrinsics.checkNotNullParameter(list, "list");
        this.agentUUID = uuid;
        this.agentName = agentName;
        ImmutableList<LogChatMessage> immutableListCopyOf = ImmutableList.copyOf((Collection) list);
        Intrinsics.checkNotNullExpressionValue(immutableListCopyOf, "copyOf(...)");
        this.messages = immutableListCopyOf;
        this.lastMessageID = lastMessageID;
    }

    @Override // com.lumiyaviewer.lumiya.cloud.common.Bundleable
    public Bundle toBundle() {
        Bundle $this$toBundle_u24lambda_u241 = new Bundle();
        $this$toBundle_u24lambda_u241.putString("agentUUID", this.agentUUID.toString());
        $this$toBundle_u24lambda_u241.putString("agentName", this.agentName);
        $this$toBundle_u24lambda_u241.putLong("lastMessageID", this.lastMessageID);
        int size = this.messages.size();
        Bundle[] bundleArr = new Bundle[size];
        for (int i = 0; i < size; i++) {
            bundleArr[i] = this.messages.get(i).toBundle();
        }
        $this$toBundle_u24lambda_u241.putParcelableArray("messages", bundleArr);
        return $this$toBundle_u24lambda_u241;
    }
}
