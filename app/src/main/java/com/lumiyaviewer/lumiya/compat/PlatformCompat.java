package com.lumiyaviewer.lumiya.compat;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PlatformCompat.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J(\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u0004H\u0007J(\u0010\r\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u0004H\u0007J(\u0010\u000e\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u0004H\u0007J\u0010\u0010\u000f\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\u0004H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082D¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/compat/PlatformCompat;", "", "()V", "MUTABILITY_FLAGS", "", "getActivity", "Landroid/app/PendingIntent;", "context", "Landroid/content/Context;", "requestCode", "intent", "Landroid/content/Intent;", "flags", "getBroadcast", "getService", "withMutability", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PlatformCompat {
    public static final PlatformCompat INSTANCE = new PlatformCompat();
    private static final int MUTABILITY_FLAGS = 100663296;

    private PlatformCompat() {
    }

    @JvmStatic
    public static final int withMutability(int flags) {
        return (MUTABILITY_FLAGS & flags) == 0 ? 67108864 | flags : flags;
    }

    @JvmStatic
    public static final PendingIntent getActivity(Context context, int requestCode, Intent intent, int flags) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(intent, "intent");
        PendingIntent activity = PendingIntent.getActivity(context, requestCode, intent, withMutability(flags));
        Intrinsics.checkNotNullExpressionValue(activity, "getActivity(...)");
        return activity;
    }

    @JvmStatic
    public static final PendingIntent getService(Context context, int requestCode, Intent intent, int flags) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(intent, "intent");
        PendingIntent service = PendingIntent.getService(context, requestCode, intent, withMutability(flags));
        Intrinsics.checkNotNullExpressionValue(service, "getService(...)");
        return service;
    }

    @JvmStatic
    public static final PendingIntent getBroadcast(Context context, int requestCode, Intent intent, int flags) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(intent, "intent");
        PendingIntent broadcast = PendingIntent.getBroadcast(context, requestCode, intent, withMutability(flags));
        Intrinsics.checkNotNullExpressionValue(broadcast, "getBroadcast(...)");
        return broadcast;
    }
}
