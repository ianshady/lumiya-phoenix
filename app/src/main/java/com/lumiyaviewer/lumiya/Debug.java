package com.lumiyaviewer.lumiya;

import kotlin.text.KtTextDefaults;

import android.util.Log;
import com.google.common.net.HttpHeaders;
import java.nio.ByteBuffer;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: Debug.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u0003\n\u0000\n\u0002\u0010\u000b\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J-\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0016\u0010\b\u001a\f\u0012\b\b\u0001\u0012\u0004\u0018\u00010\u00010\t\"\u0004\u0018\u00010\u0001H\u0007¢\u0006\u0002\u0010\nJ\u0018\u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\f\u001a\u00020\rH\u0007J\u0018\u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u000e\u001a\u00020\u000fH\u0007J \u0010\u000b\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0007J\u0010\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u0004H\u0007J-\u0010\u0013\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00042\u0016\u0010\b\u001a\f\u0012\b\b\u0001\u0012\u0004\u0018\u00010\u00010\t\"\u0004\u0018\u00010\u0001H\u0007¢\u0006\u0002\u0010\nJ\u0010\u0010\u0014\u001a\u00020\u00062\u0006\u0010\u0015\u001a\u00020\u0016H\u0007J\b\u0010\u0017\u001a\u00020\u0018H\u0007R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087D¢\u0006\u0002\n\u0000¨\u0006\u0019"}, d2 = {"Lcom/lumiyaviewer/lumiya/Debug;", "", "()V", "LOG_TAG", "", "AlwaysPrintf", "", "str", "objArr", "", "(Ljava/lang/String;[Ljava/lang/Object;)V", "DumpBuffer", "byteBuffer", "Ljava/nio/ByteBuffer;", "bytes", "", "i", "", "Log", "Printf", HttpHeaders.WARNING, "th", "", "isDebugBuild", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class Debug {
    public static final Debug INSTANCE = new Debug();
    public static final String LOG_TAG = "Lumiya";

    private Debug() {
    }

    @JvmStatic
    public static final void AlwaysPrintf(String str, Object... objArr) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(objArr, "objArr");
        StackTraceElement stackTraceElement = Thread.currentThread().getStackTrace()[3];
        String className = stackTraceElement.getClassName();
        String str2 = LOG_TAG;
        StringBuilder sbAppend = new StringBuilder().append('[');
        Intrinsics.checkNotNull(className);
        String strSubstring = className.substring(KtTextDefaults.lastIndexOf$default((CharSequence) className, '.', 0, false, 6, (Object) null) + 1);
        Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
        StringBuilder sbAppend2 = sbAppend.append(strSubstring).append("::").append(stackTraceElement.getMethodName()).append("] ");
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        Object[] objArrCopyOf = Arrays.copyOf(objArr, objArr.length);
        String str3 = String.format(str, Arrays.copyOf(objArrCopyOf, objArrCopyOf.length));
        Intrinsics.checkNotNullExpressionValue(str3, "format(...)");
        Log.d(str2, sbAppend2.append(str3).toString());
    }

    @JvmStatic
    public static final void DumpBuffer(String str, ByteBuffer byteBuffer) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(byteBuffer, "byteBuffer");
    }

    @JvmStatic
    public static final void DumpBuffer(String str, byte[] bytes) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(bytes, "bytes");
    }

    @JvmStatic
    public static final void DumpBuffer(String str, byte[] bytes, int i) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(bytes, "bytes");
    }

    @JvmStatic
    public static final void Log(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
    }

    @JvmStatic
    public static final void Printf(String str, Object... objArr) {
        Intrinsics.checkNotNullParameter(str, "str");
        Intrinsics.checkNotNullParameter(objArr, "objArr");
    }

    @JvmStatic
    public static final void Warning(Throwable th) {
        Intrinsics.checkNotNullParameter(th, "th");
    }

    @JvmStatic
    public static final boolean isDebugBuild() {
        return false;
    }
}
