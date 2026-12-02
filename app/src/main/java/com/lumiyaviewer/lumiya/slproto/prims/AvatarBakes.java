package com.lumiyaviewer.lumiya.slproto.prims;

import com.lumiyaviewer.lumiya.slproto.avatar.AvatarTextureFaceIndex;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AvatarBakes.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010$\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\b\u0007\u0018\u00002\u00020\u0001B!\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00030\u0005¢\u0006\u0002\u0010\u0007J\u0013\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u0001H\u0096\u0002J\u0006\u0010\u000b\u001a\u00020\u0003J\u0010\u0010\f\u001a\u0004\u0018\u00010\u00032\u0006\u0010\r\u001a\u00020\u0006J\b\u0010\u000e\u001a\u00020\u000fH\u0016R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0006\u0012\u0004\u0012\u00020\u00030\u0005X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/AvatarBakes;", "", "avatarUUID", "Ljava/util/UUID;", "bakes", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/AvatarTextureFaceIndex;", "(Ljava/util/UUID;Ljava/util/Map;)V", "equals", "", "obj", "getAvatarUUID", "getBake", "faceIndex", "hashCode", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AvatarBakes {
    private final UUID avatarUUID;
    private final Map<AvatarTextureFaceIndex, UUID> bakes;

    public AvatarBakes(UUID avatarUUID, Map<AvatarTextureFaceIndex, UUID> bakes) {
        Intrinsics.checkNotNullParameter(avatarUUID, "avatarUUID");
        Intrinsics.checkNotNullParameter(bakes, "bakes");
        this.avatarUUID = avatarUUID;
        EnumMap copy = new EnumMap(AvatarTextureFaceIndex.class);
        copy.putAll(bakes);
        Map<AvatarTextureFaceIndex, UUID> mapUnmodifiableMap = Collections.unmodifiableMap(copy);
        Intrinsics.checkNotNullExpressionValue(mapUnmodifiableMap, "unmodifiableMap(...)");
        this.bakes = mapUnmodifiableMap;
    }

    public final UUID getAvatarUUID() {
        return this.avatarUUID;
    }

    public final UUID getBake(AvatarTextureFaceIndex faceIndex) {
        Intrinsics.checkNotNullParameter(faceIndex, "faceIndex");
        return this.bakes.get(faceIndex);
    }

    public boolean equals(Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof AvatarBakes) {
            return Intrinsics.areEqual(this.avatarUUID, ((AvatarBakes) obj).avatarUUID) && Intrinsics.areEqual(this.bakes, ((AvatarBakes) obj).bakes);
        }
        return false;
    }

    public int hashCode() {
        return (this.avatarUUID.hashCode() * 31) + this.bakes.hashCode();
    }
}
