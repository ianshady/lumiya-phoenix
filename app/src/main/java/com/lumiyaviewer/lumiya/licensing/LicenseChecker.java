package com.lumiyaviewer.lumiya.licensing;

import android.content.Context;
import android.os.Handler;
import com.lumiyaviewer.lumiya.phoenix.R;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LicenseChecker.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0016\u0018\u0000 \b2\u00020\u0001:\u0001\bB\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0001¢\u0006\u0002\u0010\u0007¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/licensing/LicenseChecker;", "", "context", "Landroid/content/Context;", "handler", "Landroid/os/Handler;", "payload", "(Landroid/content/Context;Landroid/os/Handler;Ljava/lang/Object;)V", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class LicenseChecker {
    public static final String APP_STORE_NAME = "Google Play";
    public static final String APP_STORE_URL = "https://play.google.com/store/apps/details?id=com.lumiyaviewer.lumiya";
    public static final String CLOUD_PLUGIN_URL = "https://play.google.com/store/apps/details?id=com.lumiyaviewer.lumiya.cloud";
    public static final int MSG_LICENSING_ALLOW = com.lumiyaviewer.lumiya.R.id.msg_licensing_allow;
    public static final int MSG_LICENSING_APP_ERROR = com.lumiyaviewer.lumiya.R.id.msg_licensing_app_error;
    public static final int MSG_LICENSING_DONT_ALLOW = com.lumiyaviewer.lumiya.R.id.msg_licensing_dont_allow;
    public static final String VOICE_PLUGIN_URL = "https://play.google.com/store/apps/details?id=com.lumiyaviewer.lumiya.voice";

    public LicenseChecker(Context context, Handler handler, Object payload) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(handler, "handler");
        Intrinsics.checkNotNullParameter(payload, "payload");
        handler.obtainMessage(R.id.msg_licensing_allow, payload).sendToTarget();
    }
}
