package com.lumiyaviewer.lumiya.utils;

import com.google.common.base.Strings;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: UUIDPool.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \u00042\b\u0012\u0004\u0012\u00020\u00020\u0001:\u0001\u0004B\u0005¢\u0006\u0002\u0010\u0003¨\u0006\u0005"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/UUIDPool;", "Lcom/lumiyaviewer/lumiya/utils/InternPool;", "Ljava/util/UUID;", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class UUIDPool extends InternPool<UUID> {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final UUID ZeroUUID = new UUID(0, 0);
    private static final UUIDPool instance = new UUIDPool();

    @JvmStatic
    public static final UUIDPool getInstance() {
        return INSTANCE.getInstance();
    }

    @JvmStatic
    public static final UUID getUUID(long j, long j2) {
        return INSTANCE.getUUID(j, j2);
    }

    @JvmStatic
    public static final UUID getUUID(String str) {
        return INSTANCE.getUUID(str);
    }

    @JvmStatic
    public static final UUID getUUID(UUID uuid) {
        return INSTANCE.getUUID(uuid);
    }

    @JvmStatic
    public static final UUID setUUID(UUID uuid, long j, long j2) {
        return INSTANCE.setUUID(uuid, j, j2);
    }

    /* JADX INFO: compiled from: UUIDPool.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0007\u001a\u00020\u0006H\u0007J\u0010\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\u0004H\u0007J\u0018\u0010\b\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u000bH\u0007J\u0014\u0010\b\u001a\u0004\u0018\u00010\u00042\b\u0010\r\u001a\u0004\u0018\u00010\u000eH\u0007J\"\u0010\u000f\u001a\u00020\u00042\b\u0010\t\u001a\u0004\u0018\u00010\u00042\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u000bH\u0007R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/UUIDPool$Companion;", "", "()V", "ZeroUUID", "Ljava/util/UUID;", "instance", "Lcom/lumiyaviewer/lumiya/utils/UUIDPool;", "getInstance", "getUUID", "uuid", "mostSig", "", "leastSig", "str", "", "setUUID", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final UUIDPool getInstance() {
            return UUIDPool.instance;
        }

        @JvmStatic
        public final UUID getUUID(long mostSig, long leastSig) {
            return UUIDPool.instance.intern(new UUID(mostSig, leastSig));
        }

        @JvmStatic
        public final UUID getUUID(String str) {
            if (Strings.isNullOrEmpty(str)) {
                return null;
            }
            UUIDPool uUIDPool = UUIDPool.instance;
            UUID uuidFromString = UUID.fromString(str);
            Intrinsics.checkNotNullExpressionValue(uuidFromString, "fromString(...)");
            return uUIDPool.intern(uuidFromString);
        }

        @JvmStatic
        public final UUID getUUID(UUID uuid) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            return UUIDPool.instance.intern(uuid);
        }

        @JvmStatic
        public final UUID setUUID(UUID uuid, long mostSig, long leastSig) {
            if (uuid == null || uuid.getMostSignificantBits() != mostSig || uuid.getLeastSignificantBits() != leastSig) {
                return UUIDPool.instance.intern(new UUID(mostSig, leastSig));
            }
            return uuid;
        }
    }
}
