package com.lumiyaviewer.lumiya.slproto.avatar;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: SLScriptPermissions.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0010\b\u0086\u0081\u0002\u0018\u0000 \u00142\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0014B\u0017\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u0006\u0010\u0007\u001a\u00020\u0005J\u0006\u0010\b\u001a\u00020\u0003R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000fj\u0002\b\u0010j\u0002\b\u0011j\u0002\b\u0012j\u0002\b\u0013¨\u0006\u0015"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLScriptPermissions;", "", "permMask", "", "message", "", "(Ljava/lang/String;IILjava/lang/String;)V", "getMessage", "getPermMask", "SCRIPT_PERMISSION_DEBIT", "SCRIPT_PERMISSION_TAKE_CONTROLS", "SCRIPT_PERMISSION_REMAP_CONTROLS", "SCRIPT_PERMISSION_TRIGGER_ANIMATION", "SCRIPT_PERMISSION_ATTACH", "SCRIPT_PERMISSION_RELEASE_OWNERSHIP", "SCRIPT_PERMISSION_CHANGE_LINKS", "SCRIPT_PERMISSION_CHANGE_JOINTS", "SCRIPT_PERMISSION_CHANGE_PERMISSIONS", "SCRIPT_PERMISSION_TRACK_CAMERA", "SCRIPT_PERMISSION_CONTROL_CAMERA", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum SLScriptPermissions {
    SCRIPT_PERMISSION_DEBIT(2, "take Linden dollars (L$) from you"),
    SCRIPT_PERMISSION_TAKE_CONTROLS(4, "act on your control inputs"),
    SCRIPT_PERMISSION_REMAP_CONTROLS(8, "remap your control inputs"),
    SCRIPT_PERMISSION_TRIGGER_ANIMATION(16, "animate your avatar"),
    SCRIPT_PERMISSION_ATTACH(32, "attach to your avatar"),
    SCRIPT_PERMISSION_RELEASE_OWNERSHIP(64, "release ownership and become public"),
    SCRIPT_PERMISSION_CHANGE_LINKS(128, "link and delink from other objects"),
    SCRIPT_PERMISSION_CHANGE_JOINTS(256, "add and remove joints with other objects"),
    SCRIPT_PERMISSION_CHANGE_PERMISSIONS(512, "change its permissions"),
    SCRIPT_PERMISSION_TRACK_CAMERA(1024, "track your camera"),
    SCRIPT_PERMISSION_CONTROL_CAMERA(2048, "control your camera"),
    // BUILD 9.64: known LSL permission bits above the
    // original enum's 2048 ceiling (Firestorm
    // SCRIPT_PERMISSIONS, bits 1..20). Without these the
    // event ctor filtered them out of both the dialog
    // text and the ScriptAnswerYes mask -- e.g. a club
    // entrance requesting PERMISSION_TELEPORT (4096)
    // was granted 3124 instead of 7220 and did nothing.
    SCRIPT_PERMISSION_TELEPORT(4096, "teleport your agent"),
    SCRIPT_PERMISSION_JOIN_EXPERIENCE(8192, "join an experience"),
    SCRIPT_PERMISSION_SILENT_ESTATE_ACCESS(16384, "silently manage estate access"),
    SCRIPT_PERMISSION_OVERRIDE_ANIMATIONS(32768, "override your animations"),
    SCRIPT_PERMISSION_RETURN_OBJECTS(65536, "return objects"),
    SCRIPT_PERMISSION_FORCE_SIT(131072, "force you to sit"),
    SCRIPT_PERMISSION_CHANGE_ENVIRONMENT(262144, "change environment settings"),
    SCRIPT_PERMISSION_PRIVILEGED_LAND_ACCESS(524288, "use privileged land access"),
    SCRIPT_PERMISSION_GAME_CONTROL_INPUTS(1048576, "use game control inputs");

    private final String message;
    private final int permMask;
    private static final /* synthetic */ SLScriptPermissions[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    public static EnumEntries<SLScriptPermissions> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final SLScriptPermissions[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    SLScriptPermissions(int permMask, String message) {
        this.permMask = permMask;
        this.message = message;
    }

    /* JADX INFO: compiled from: SLScriptPermissions.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0013\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004H\u0007¢\u0006\u0002\u0010\u0006¨\u0006\u0007"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/avatar/SLScriptPermissions$Companion;", "", "()V", "valuesCustom", "", "Lcom/lumiyaviewer/lumiya/slproto/avatar/SLScriptPermissions;", "()[Lcom/lumiyaviewer/lumiya/slproto/avatar/SLScriptPermissions;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLScriptPermissions[] valuesCustom() {
            return SLScriptPermissions.values();
        }
    }

    public final String getMessage() {
        return this.message;
    }

    public final int getPermMask() {
        return this.permMask;
    }
}
