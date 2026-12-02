package com.lumiyaviewer.lumiya.ui.render.vr;

import android.app.Activity;
import kotlin.Metadata;

/* JADX INFO: compiled from: VrRuntime.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\bf\u0018\u00002\u00020\u0001J\u0018\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H&J\b\u0010\b\u001a\u00020\tH&¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/VrRuntime;", "", "createSession", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession;", "activity", "Landroid/app/Activity;", "listener", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Listener;", "getRuntimeId", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public interface VrRuntime {
    VrSession createSession(Activity activity, VrSession.Listener listener);

    String getRuntimeId();
}
