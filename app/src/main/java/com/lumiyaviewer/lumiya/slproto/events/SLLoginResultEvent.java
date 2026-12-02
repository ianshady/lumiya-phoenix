package com.lumiyaviewer.lumiya.slproto.events;

import java.util.UUID;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: SLLoginResultEvent.kt */
/* JADX INFO: loaded from: classes7.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u000b2\u00020\u0001:\u0001\u000bB#\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007¢\u0006\u0002\u0010\bB+\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007\u0012\u0006\u0010\t\u001a\u00020\u0003¢\u0006\u0002\u0010\nR\u0012\u0010\u0006\u001a\u0004\u0018\u00010\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0012\u0010\u0004\u001a\u0004\u0018\u00010\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLLoginResultEvent;", "", "success", "", "message", "", "activeAgentUUID", "Ljava/util/UUID;", "(ZLjava/lang/String;Ljava/util/UUID;)V", "mfaRequired", "(ZLjava/lang/String;Ljava/util/UUID;Z)V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SLLoginResultEvent {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public final UUID activeAgentUUID;
    public final String message;
    public final boolean mfaRequired;
    public final boolean success;

    public /* synthetic */ SLLoginResultEvent(boolean z, String str, UUID uuid, boolean z2, DefaultConstructorMarker defaultConstructorMarker) {
        this(z, str, uuid, z2);
    }

    @JvmStatic
    public static final SLLoginResultEvent mfaChallenge(String str, UUID uuid) {
        return INSTANCE.mfaChallenge(str, uuid);
    }

    private SLLoginResultEvent(boolean success, String message, UUID activeAgentUUID, boolean mfaRequired) {
        this.success = success;
        this.message = message;
        this.activeAgentUUID = activeAgentUUID;
        this.mfaRequired = mfaRequired;
    }

    public SLLoginResultEvent(boolean success, String message, UUID activeAgentUUID) {
        this(success, message, activeAgentUUID, false);
    }

    /* JADX INFO: compiled from: SLLoginResultEvent.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001c\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\bH\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/events/SLLoginResultEvent$Companion;", "", "()V", "mfaChallenge", "Lcom/lumiyaviewer/lumiya/slproto/events/SLLoginResultEvent;", "message", "", "activeAgentUUID", "Ljava/util/UUID;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLLoginResultEvent mfaChallenge(String message, UUID activeAgentUUID) {
            return new SLLoginResultEvent(false, message, activeAgentUUID, true, null);
        }
    }
}
