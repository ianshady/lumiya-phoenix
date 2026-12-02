package com.lumiyaviewer.lumiya.ui.render.vr;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.provider.Settings;
import android.text.TextUtils;
import com.lumiyaviewer.lumiya.Debug;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OpenXrRuntimeCapabilities.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J(\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0014\u001a\u00020\u00042\u0006\u0010\u0015\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u0013H\u0002J\u0010\u0010\u0017\u001a\u00020\u00132\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0010\u0010\u0018\u001a\u00020\u000f2\u0006\u0010\u0019\u001a\u00020\u000fH\u0002J\u0018\u0010\u001a\u001a\u00020\u00132\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u001b\u001a\u00020\u001cH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/OpenXrRuntimeCapabilities;", "", "()V", "OPENXR_RUNTIME_BROKER_AUTHORITY", "", "OPENXR_SYSTEM_RUNTIME_BROKER_AUTHORITY", "PREF_OPENXR_ENABLED", "PREF_OPENXR_FORCE_ENABLE", "PREF_OPENXR_ROLLOUT_PERCENT", "PREF_OPENXR_STAGE", "STAGE_BETA", "STAGE_DISABLED", "STAGE_DOGFOOD", "STAGE_GENERAL", "deviceBucket", "", "context", "Landroid/content/Context;", "isEligibleForStage", "", "stage", "rolloutPercent", "forceEnable", "isRuntimeCapable", "normalizePercent", "rawPercent", "shouldUseOpenXr", "preferences", "Landroid/content/SharedPreferences;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OpenXrRuntimeCapabilities {
    public static final OpenXrRuntimeCapabilities INSTANCE = new OpenXrRuntimeCapabilities();
    private static final String OPENXR_RUNTIME_BROKER_AUTHORITY = "org.khronos.openxr.runtime_broker";
    private static final String OPENXR_SYSTEM_RUNTIME_BROKER_AUTHORITY = "org.khronos.openxr.system_runtime_broker";
    public static final String PREF_OPENXR_ENABLED = "pref_vr_openxr_enabled";
    public static final String PREF_OPENXR_FORCE_ENABLE = "pref_vr_openxr_force_enable";
    public static final String PREF_OPENXR_ROLLOUT_PERCENT = "pref_vr_openxr_rollout_percent";
    public static final String PREF_OPENXR_STAGE = "pref_vr_openxr_stage";
    public static final String STAGE_BETA = "beta";
    public static final String STAGE_DISABLED = "disabled";
    public static final String STAGE_DOGFOOD = "dogfood";
    public static final String STAGE_GENERAL = "general";

    private OpenXrRuntimeCapabilities() {
    }

    @JvmStatic
    public static final boolean shouldUseOpenXr(Context context, SharedPreferences preferences) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(preferences, "preferences");
        if (!preferences.getBoolean(PREF_OPENXR_ENABLED, false)) {
            Debug.Printf("VR metrics: OpenXR disabled by feature flag", new Object[0]);
            return false;
        }
        String stage = preferences.getString(PREF_OPENXR_STAGE, STAGE_DISABLED);
        if (stage == null) {
            stage = STAGE_DISABLED;
        }
        int rolloutPercent = INSTANCE.normalizePercent(preferences.getInt(PREF_OPENXR_ROLLOUT_PERCENT, 0));
        boolean forceEnable = preferences.getBoolean(PREF_OPENXR_FORCE_ENABLE, false);
        if (!forceEnable && Intrinsics.areEqual(STAGE_DISABLED, stage)) {
            Debug.Printf("VR metrics: OpenXR stage is disabled, fallback to cardboard", new Object[0]);
            return false;
        }
        if (!INSTANCE.isEligibleForStage(context, stage, rolloutPercent, forceEnable)) {
            Debug.Printf("VR metrics: OpenXR staged rollout filtered this device (stage=%s, percent=%d)", stage, Integer.valueOf(rolloutPercent));
            return false;
        }
        if (!INSTANCE.isRuntimeCapable(context)) {
            Debug.Printf("VR metrics: OpenXR capability probe failed, fallback to cardboard", new Object[0]);
            return false;
        }
        return true;
    }

    private final boolean isRuntimeCapable(Context context) {
        if (!OpenXrRuntime.INSTANCE.isBackendInstalled()) {
            Debug.Printf("VR metrics: native OpenXR session backend is not installed", new Object[0]);
            return false;
        }
        PackageManager packageManager = context.getPackageManager();
        Intrinsics.checkNotNullExpressionValue(packageManager, "getPackageManager(...)");
        return (packageManager.resolveContentProvider(OPENXR_RUNTIME_BROKER_AUTHORITY, 0) == null && packageManager.resolveContentProvider(OPENXR_SYSTEM_RUNTIME_BROKER_AUTHORITY, 0) == null) ? false : true;
    }

    private final boolean isEligibleForStage(Context context, String stage, int rolloutPercent, boolean forceEnable) {
        if (forceEnable || Intrinsics.areEqual(STAGE_GENERAL, stage)) {
            return true;
        }
        int effectiveRollout = rolloutPercent;
        if (Intrinsics.areEqual(STAGE_DOGFOOD, stage)) {
            effectiveRollout = Math.max(1, Math.min(effectiveRollout, 10));
        } else if (Intrinsics.areEqual(STAGE_BETA, stage)) {
            effectiveRollout = Math.max(1, Math.min(effectiveRollout, 50));
        }
        return deviceBucket(context) < effectiveRollout;
    }

    private final int normalizePercent(int rawPercent) {
        if (rawPercent < 0) {
            return 0;
        }
        return Math.min(rawPercent, 100);
    }

    private final int deviceBucket(Context context) {
        String androidId = Settings.Secure.getString(context.getContentResolver(), "android_id");
        if (TextUtils.isEmpty(androidId)) {
            return 100;
        }
        return Math.floorMod(androidId.hashCode(), 100);
    }
}
