package com.lumiyaviewer.lumiya.slproto.modules.mutelist;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: MuteListKey.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0019\b\u0016\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b¢\u0006\u0002\u0010\tJ\u0013\u0010\n\u001a\u00020\u000b2\b\u0010\f\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\b\u0010\r\u001a\u00020\u000eH\u0016R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListKey;", "", "muteListEntry", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListEntry;", "(Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteListEntry;)V", "muteType", "Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteType;", "uuid", "Ljava/util/UUID;", "(Lcom/lumiyaviewer/lumiya/slproto/modules/mutelist/MuteType;Ljava/util/UUID;)V", "equals", "", "obj", "hashCode", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class MuteListKey {
    public final MuteType muteType;
    public final UUID uuid;

    public MuteListKey(MuteListEntry muteListEntry) {
        Intrinsics.checkNotNullParameter(muteListEntry, "muteListEntry");
        this.muteType = muteListEntry.type;
        this.uuid = muteListEntry.uuid;
    }

    public MuteListKey(MuteType muteType, UUID uuid) {
        Intrinsics.checkNotNullParameter(muteType, "muteType");
        this.muteType = muteType;
        this.uuid = uuid;
    }

    public boolean equals(Object obj) {
        if (!(obj instanceof MuteListKey) || this.muteType != ((MuteListKey) obj).muteType) {
            return false;
        }
        if ((this.uuid == null) != (((MuteListKey) obj).uuid == null)) {
            return false;
        }
        return this.uuid == null || Intrinsics.areEqual(this.uuid, ((MuteListKey) obj).uuid);
    }

    public int hashCode() {
        int hashCode = this.muteType.hashCode() + 0;
        return this.uuid != null ? this.uuid.hashCode() + hashCode : hashCode;
    }
}
