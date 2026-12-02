package com.lumiyaviewer.lumiya.slproto.prims;

import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: PartSysData.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0007\n\u0002\b\b\u0018\u0000 \u00102\u00020\u0001:\u0001\u0010B\u0005¢\u0006\u0002\u0010\u0002R\u0012\u0010\u0003\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0005\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u0006\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\b\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\n\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000b\u001a\u00020\u00048\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\f\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\r\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000e\u001a\u00020\t8\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u000f\u001a\u00020\u00078\u0006@\u0006X\u0087\u000e¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PartData;", "", "()V", "blendFuncDest", "", "blendFuncSource", "endColor", "", "endGlow", "", "endScale", "flags", "maxAge", "startColor", "startGlow", "startScale", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PartData {
    public static final int BEAM = 512;
    public static final int BF_COUNT = 10;
    public static final int BF_DEST_COLOR = 2;
    public static final int BF_ONE = 0;
    public static final int BF_ONE_MINUS_DEST_COLOR = 4;
    public static final int BF_ONE_MINUS_SOURCE_ALPHA = 9;
    public static final int BF_ONE_MINUS_SOURCE_COLOR = 5;
    public static final int BF_SOURCE_ALPHA = 7;
    public static final int BF_SOURCE_COLOR = 3;
    public static final int BF_UNSUPPORTED_DEST_ALPHA = 6;
    public static final int BF_UNSUPPORTED_ONE_MINUS_DEST_ALPHA = 8;
    public static final int BF_ZERO = 1;
    public static final int BOUNCE = 4;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public static final int DATA_BLEND = 131072;
    public static final int DATA_GLOW = 65536;
    public static final int EMISSIVE = 256;
    public static final int FOLLOW_SRC = 16;
    public static final int FOLLOW_VELOCITY = 32;
    public static final int INTERP_COLOR = 1;
    public static final int INTERP_SCALE = 2;
    public static final int RIBBON = 1024;
    public static final int TARGET_LINEAR = 128;
    public static final int TARGET_POS = 64;
    public static final int WIND = 8;
    public float endGlow;
    public int flags;
    public float maxAge;
    public float startGlow;
    public float[] startColor = {1.0f, 1.0f, 1.0f, 1.0f};
    public float[] endColor = {1.0f, 1.0f, 1.0f, 1.0f};
    public float[] startScale = {1.0f, 1.0f};
    public float[] endScale = {1.0f, 1.0f};
    public int blendFuncSource = 7;
    public int blendFuncDest = 9;

    @JvmStatic
    public static final boolean validBlendFunc(int i) {
        return INSTANCE.validBlendFunc(i);
    }

    /* JADX INFO: compiled from: PartSysData.kt */
    @Metadata(d1 = {"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0018\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/prims/PartData$Companion;", "", "()V", "BEAM", "", "BF_COUNT", "BF_DEST_COLOR", "BF_ONE", "BF_ONE_MINUS_DEST_COLOR", "BF_ONE_MINUS_SOURCE_ALPHA", "BF_ONE_MINUS_SOURCE_COLOR", "BF_SOURCE_ALPHA", "BF_SOURCE_COLOR", "BF_UNSUPPORTED_DEST_ALPHA", "BF_UNSUPPORTED_ONE_MINUS_DEST_ALPHA", "BF_ZERO", "BOUNCE", "DATA_BLEND", "DATA_GLOW", "EMISSIVE", "FOLLOW_SRC", "FOLLOW_VELOCITY", "INTERP_COLOR", "INTERP_SCALE", "RIBBON", "TARGET_LINEAR", "TARGET_POS", "WIND", "validBlendFunc", "", "func", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final boolean validBlendFunc(int func) {
            return func >= 0 && func < 10 && func != 6 && func != 8;
        }
    }
}
