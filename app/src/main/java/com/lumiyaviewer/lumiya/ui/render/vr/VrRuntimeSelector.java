package com.lumiyaviewer.lumiya.ui.render.vr;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.ui.render.VrIntentContract;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: VrRuntimeSelector.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u0004H\u0007J\u001a\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/VrRuntimeSelector;", "", "()V", "EXTRA_RUNTIME_ID", "", "PREF_VR_RUNTIME", "putRuntime", "", "intent", "Landroid/content/Intent;", "runtimeId", "selectRuntime", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrRuntime;", "context", "Landroid/content/Context;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VrRuntimeSelector {
    public static final String EXTRA_RUNTIME_ID = "com.lumiyaviewer.lumiya.ui.render.vr.RUNTIME_ID";
    public static final VrRuntimeSelector INSTANCE = new VrRuntimeSelector();
    private static final String PREF_VR_RUNTIME = "pref_vr_runtime";

    private VrRuntimeSelector() {
    }

    @JvmStatic
    public static final VrRuntime selectRuntime(Context context, Intent intent) {
        Intrinsics.checkNotNullParameter(context, "context");
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        String requestedId = intent != null ? intent.getStringExtra(EXTRA_RUNTIME_ID) : null;
        if (requestedId == null && intent != null) {
            String requestedMode = VrIntentContract.sanitizeRuntime(intent.getStringExtra(VrIntentContract.EXTRA_VR_RUNTIME));
            if (Intrinsics.areEqual("openxr", requestedMode) || Intrinsics.areEqual("cardboard", requestedMode)) {
                requestedId = requestedMode;
            }
        }
        if (requestedId == null) {
            requestedId = preferences.getString(PREF_VR_RUNTIME, "auto");
        }
        Intrinsics.checkNotNull(preferences);
        boolean openXrAllowed = OpenXrRuntimeCapabilities.shouldUseOpenXr(context, preferences);
        if ((StringsKt.equals("openxr", requestedId, true) || StringsKt.equals("auto", requestedId, true)) && openXrAllowed) {
            Debug.Printf("VR metrics: selected runtime=%s", "openxr");
            return new OpenXrRuntime();
        }
        if (StringsKt.equals("openxr", requestedId, true) && !openXrAllowed) {
            Debug.Printf("VR metrics: OpenXR requested but unavailable, falling back to cardboard.", new Object[0]);
        }
        Debug.Printf("VR metrics: selected runtime=%s", "cardboard");
        return new CardboardRuntime();
    }

    @JvmStatic
    public static final void putRuntime(Intent intent, String runtimeId) {
        Intrinsics.checkNotNullParameter(intent, "intent");
        Intrinsics.checkNotNullParameter(runtimeId, "runtimeId");
        intent.putExtra(EXTRA_RUNTIME_ID, runtimeId);
        intent.putExtra(VrIntentContract.EXTRA_VR_RUNTIME, StringsKt.equals("openxr", runtimeId, true) ? "openxr" : "cardboard");
    }
}
