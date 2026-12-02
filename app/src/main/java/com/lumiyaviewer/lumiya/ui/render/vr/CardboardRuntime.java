package com.lumiyaviewer.lumiya.ui.render.vr;

import android.app.Activity;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CardboardRuntime.kt */
/* JADX INFO: loaded from: classes12.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0016\u0018\u0000 \u000b2\u00020\u0001:\u0001\u000bB\u0005¢\u0006\u0002\u0010\u0002J\u0018\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0016J\b\u0010\t\u001a\u00020\nH\u0016¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/vr/CardboardRuntime;", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrRuntime;", "()V", "createSession", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession;", "activity", "Landroid/app/Activity;", "listener", "Lcom/lumiyaviewer/lumiya/ui/render/vr/VrSession$Listener;", "getRuntimeId", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class CardboardRuntime implements VrRuntime {
    public static final String ID = "cardboard";

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrRuntime
    public String getRuntimeId() {
        return "cardboard";
    }

    @Override // com.lumiyaviewer.lumiya.ui.render.vr.VrRuntime
    public VrSession createSession(Activity activity, VrSession.Listener listener) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        Intrinsics.checkNotNullParameter(listener, "listener");
        return new GvrVrSessionAdapter(activity, "cardboard", listener, true);
    }
}
