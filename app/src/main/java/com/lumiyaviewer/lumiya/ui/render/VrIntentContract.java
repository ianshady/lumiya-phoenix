package com.lumiyaviewer.lumiya.ui.render;

import com.google.vr.cardboard.VrSettingsProviderContract;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VrIntentContract.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\t\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u000b\u001a\u00020\u00042\b\u0010\f\u001a\u0004\u0018\u00010\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/VrIntentContract;", "", "()V", "ACTION_LEGACY_CARDBOARD_ENTRY", "", "ACTION_VR_ENTRY", "ALIAS_VR_ACTIVITY_CLASS", "EXTRA_VR_RUNTIME", "VR_RUNTIME_AUTO", "VR_RUNTIME_CARDBOARD", "VR_RUNTIME_OPENXR", "sanitizeRuntime", VrSettingsProviderContract.SETTING_VALUE_KEY, "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VrIntentContract {
    public static final String ACTION_LEGACY_CARDBOARD_ENTRY = "com.lumiyaviewer.lumiya.ui.render.CardboardActivity";
    public static final String ACTION_VR_ENTRY = "com.lumiyaviewer.lumiya.ui.render.VrActivity";
    public static final String ALIAS_VR_ACTIVITY_CLASS = "com.lumiyaviewer.lumiya.ui.render.VrActivity";
    public static final String EXTRA_VR_RUNTIME = "com.lumiyaviewer.lumiya.ui.render.extra.VR_RUNTIME";
    public static final VrIntentContract INSTANCE = new VrIntentContract();
    public static final String VR_RUNTIME_AUTO = "auto";
    public static final String VR_RUNTIME_CARDBOARD = "cardboard";
    public static final String VR_RUNTIME_OPENXR = "openxr";

    private VrIntentContract() {
    }

    @JvmStatic
    public static final String sanitizeRuntime(String value) {
        return (Intrinsics.areEqual(value, "openxr") || Intrinsics.areEqual(value, "cardboard")) ? value : "auto";
    }
}
