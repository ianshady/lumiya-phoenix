package com.lumiyaviewer.lumiya.data.room;

import com.google.vr.cardboard.VrSettingsProviderContract;
import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: RoomConverters.kt */
/* JADX INFO: loaded from: classes15.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005¢\u0006\u0002\u0010\u0002¨\u0006\u0004"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/room/RoomConverters;", "", "()V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class RoomConverters {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final String fromUuid(UUID uuid) {
        return INSTANCE.fromUuid(uuid);
    }

    @JvmStatic
    public static final UUID toUuid(String str) {
        return INSTANCE.toUuid(str);
    }

    /* JADX INFO: compiled from: RoomConverters.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0014\u0010\u0003\u001a\u0004\u0018\u00010\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0007J\u0014\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u0004H\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/data/room/RoomConverters$Companion;", "", "()V", "fromUuid", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "Ljava/util/UUID;", "toUuid", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final UUID toUuid(String value) {
            if (value != null) {
                return UUID.fromString(value);
            }
            return null;
        }

        @JvmStatic
        public final String fromUuid(UUID value) {
            if (value != null) {
                return value.toString();
            }
            return null;
        }
    }
}
