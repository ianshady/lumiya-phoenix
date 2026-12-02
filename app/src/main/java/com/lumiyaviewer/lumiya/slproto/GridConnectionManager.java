package com.lumiyaviewer.lumiya.slproto;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GridConnectionManager.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0016\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/GridConnectionManager;", "", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class GridConnectionManager {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final Object lock = new Object();
    private static final Map<UUID, SLGridConnection> connections = new WeakHashMap();

    @JvmStatic
    public static final SLGridConnection getConnection(UUID uuid) {
        return INSTANCE.getConnection(uuid);
    }

    @JvmStatic
    public static final void removeConnection(UUID uuid, SLGridConnection sLGridConnection) {
        INSTANCE.removeConnection(uuid, sLGridConnection);
    }

    @JvmStatic
    public static final void setConnection(UUID uuid, SLGridConnection sLGridConnection) {
        INSTANCE.setConnection(uuid, sLGridConnection);
    }

    /* JADX INFO: compiled from: GridConnectionManager.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\b\u001a\u0004\u0018\u00010\u00062\b\u0010\t\u001a\u0004\u0018\u00010\u0005H\u0007J\u001a\u0010\n\u001a\u00020\u000b2\u0006\u0010\t\u001a\u00020\u00052\b\u0010\f\u001a\u0004\u0018\u00010\u0006H\u0007J\u001a\u0010\r\u001a\u00020\u000b2\u0006\u0010\t\u001a\u00020\u00052\b\u0010\f\u001a\u0004\u0018\u00010\u0006H\u0007R\u001c\u0010\u0003\u001a\u0010\u0012\u0004\u0012\u00020\u0005\u0012\u0006\u0012\u0004\u0018\u00010\u00060\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0001X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/GridConnectionManager$Companion;", "", "()V", "connections", "", "Ljava/util/UUID;", "Lcom/lumiyaviewer/lumiya/slproto/SLGridConnection;", "lock", "getConnection", "uuid", "removeConnection", "", "gridConnection", "setConnection", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLGridConnection getConnection(UUID uuid) {
            SLGridConnection sLGridConnection;
            if (uuid != null) {
                synchronized (GridConnectionManager.lock) {
                    sLGridConnection = (SLGridConnection) GridConnectionManager.connections.get(uuid);
                }
                return sLGridConnection;
            }
            return null;
        }

        @JvmStatic
        public final void removeConnection(UUID uuid, SLGridConnection gridConnection) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            synchronized (GridConnectionManager.lock) {
                if (GridConnectionManager.connections.get(uuid) == gridConnection) {
                    GridConnectionManager.connections.remove(uuid);
                }
                Unit unit = Unit.INSTANCE;
            }
        }

        @JvmStatic
        public final void setConnection(UUID uuid, SLGridConnection gridConnection) {
            Intrinsics.checkNotNullParameter(uuid, "uuid");
            synchronized (GridConnectionManager.lock) {
                GridConnectionManager.connections.put(uuid, gridConnection);
                Unit unit = Unit.INSTANCE;
            }
        }
    }
}
