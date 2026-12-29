package com.lumiyaviewer.lumiya;

import android.app.AlarmManager;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.AssetManager;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;
import androidx.core.app.NotificationCompat;
import androidx.preference.PreferenceManager;
import com.lumiyaviewer.lumiya.compat.PlatformCompat;
import com.lumiyaviewer.lumiya.slproto.avatar.SLMoveEvents;
import com.lumiyaviewer.lumiya.ui.login.LoginActivity;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LumiyaApp.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u0000 \u00052\u00020\u0001:\u0001\u0005B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0016¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/LumiyaApp;", "Landroid/app/Application;", "()V", "onCreate", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LumiyaApp extends Application {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final DisplayMetrics displayMetrics = new DisplayMetrics();
    private static Context mContext;
    private static SharedPreferences prefs;

    @JvmStatic
    public static final String getAppVersion() {
        return INSTANCE.getAppVersion();
    }

    @JvmStatic
    public static final AssetManager getAssetManager() {
        return INSTANCE.getAssetManager();
    }

    @JvmStatic
    public static final Context getContext() {
        return INSTANCE.getContext();
    }

    @JvmStatic
    public static final SharedPreferences getDefaultSharedPreferences() {
        return INSTANCE.getDefaultSharedPreferences();
    }

    public static final Context getMContext() {
        return INSTANCE.getMContext();
    }

    @JvmStatic
    public static final boolean isSplitScreenNeeded(Context context) {
        return INSTANCE.isSplitScreenNeeded(context);
    }

    @JvmStatic
    public static final void restartApp() {
        INSTANCE.restartApp();
    }

    /* BUILD 9.73: memory-pressure trim for the bounded
     * strong caches (spec section 6). No System.gc(). */
    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        com.lumiyaviewer.lumiya.res.ResourceMemoryCache.trimAll(level);
    }

    /* BUILD 9.186: last-resort pressure guard.
     * COMPLETE-level trim (clear reclaimable
     * caches) + GC hint; RAM only, fail-open,
     * no toggle. */
    @Override
    public void onLowMemory() {
        super.onLowMemory();
        try {
            com.lumiyaviewer.lumiya.res
                    .ResourceMemoryCache.trimAll(80);
            System.gc();
        } catch (Throwable t) {
            // Fail-open.
        }
    }

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        mContext = this;
        /* BUILD 9.71: migrate saved credentials to the
         * encrypted store before anything reads them. */
        com.lumiyaviewer.lumiya.ui.accounts
                .AccountCredentialStore.migrate(this);
        GlobalOptions.INSTANCE.getInstance().initialize();
        /* BUILD 9.186: opt-in auto-clear memory
         * scheduler (default OFF). */
        com.lumiyaviewer.lumiya.ui.settings
                .AutoMemoryClear9186.init9186(this);
        /* BUILD 9.67: track the foreground activity so
         * the Privacy alarm popup can show wherever the
         * user is in the app. */
        registerActivityLifecycleCallbacks(
                new android.app.Application
                        .ActivityLifecycleCallbacks() {
            @Override public void onActivityResumed(
                    android.app.Activity activity) {
                com.lumiyaviewer.lumiya.ui.settings
                        .PrivacyAlarm
                        .setForegroundActivity(activity);
                com.lumiyaviewer.lumiya.ui.settings
                        .AutoMemoryClear9186
                        .setForeground9186(true);
            }
            @Override public void onActivityPaused(
                    android.app.Activity activity) {
                com.lumiyaviewer.lumiya.ui.settings
                        .PrivacyAlarm
                        .clearForegroundActivity(activity);
                com.lumiyaviewer.lumiya.ui.settings
                        .AutoMemoryClear9186
                        .setForeground9186(false);
            }
            @Override public void onActivityCreated(
                    android.app.Activity a,
                    android.os.Bundle b) {
            }
            @Override public void onActivityStarted(
                    android.app.Activity a) {
                /* BUILD 9.96: setActivityVisible had zero
                 * callers, so the agent paused ~10 s after
                 * login and never resumed, and background
                 * state stuck after a screen cycle. */
                GridConnectionService.setActivityVisible(a, true);
            }
            @Override public void onActivityStopped(
                    android.app.Activity a) {
                GridConnectionService.setActivityVisible(a, false);
            }
            @Override public void onActivitySaveInstanceState(
                    android.app.Activity a,
                    android.os.Bundle b) {
            }
            @Override public void onActivityDestroyed(
                    android.app.Activity a) {
            }
        });
    }

    /* JADX INFO: compiled from: LumiyaApp.kt */
    @Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\r\u001a\u00020\u000eH\u0007J\n\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0007J\b\u0010\u0011\u001a\u00020\u0006H\u0007J\b\u0010\u0012\u001a\u00020\fH\u0007J\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0006H\u0007J\b\u0010\u0016\u001a\u00020\u0017H\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R*\u0010\u0007\u001a\u0004\u0018\u00010\u00062\b\u0010\u0005\u001a\u0004\u0018\u00010\u00068\u0006@BX\u0087\u000e¢\u0006\u000e\n\u0000\u0012\u0004\b\b\u0010\u0002\u001a\u0004\b\t\u0010\nR\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/LumiyaApp$Companion;", "", "()V", "displayMetrics", "Landroid/util/DisplayMetrics;", "<set-?>", "Landroid/content/Context;", "mContext", "getMContext$annotations", "getMContext", "()Landroid/content/Context;", "prefs", "Landroid/content/SharedPreferences;", "getAppVersion", "", "getAssetManager", "Landroid/content/res/AssetManager;", "getContext", "getDefaultSharedPreferences", "isSplitScreenNeeded", "", "context", "restartApp", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        @JvmStatic
        public static /* synthetic */ void getMContext$annotations() {
        }

        private Companion() {
        }

        public final Context getMContext() {
            return LumiyaApp.mContext;
        }

        @JvmStatic
        public final String getAppVersion() {
            try {
                Context mContext = getMContext();
                Intrinsics.checkNotNull(mContext);
                PackageManager packageManager = mContext.getPackageManager();
                Context mContext2 = getMContext();
                Intrinsics.checkNotNull(mContext2);
                String str = packageManager.getPackageInfo(mContext2.getPackageName(), 0).versionName;
                return str == null ? "" : str;
            } catch (Exception e) {
                return "";
            }
        }

        @JvmStatic
        public final AssetManager getAssetManager() {
            Context mContext = getMContext();
            if (mContext != null) {
                return mContext.getAssets();
            }
            return null;
        }

        @JvmStatic
        public final Context getContext() {
            Context mContext = getMContext();
            Intrinsics.checkNotNull(mContext);
            return mContext;
        }

        @JvmStatic
        public final SharedPreferences getDefaultSharedPreferences() {
            if (LumiyaApp.prefs == null) {
                LumiyaApp.prefs = PreferenceManager.getDefaultSharedPreferences(getContext());
            }
            SharedPreferences sharedPreferences = LumiyaApp.prefs;
            Intrinsics.checkNotNull(sharedPreferences);
            return sharedPreferences;
        }

        @JvmStatic
        public final boolean isSplitScreenNeeded(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            String string = getDefaultSharedPreferences().getString("split_screens", "auto");
            String pref = string != null ? string : "auto";
            if (Intrinsics.areEqual(pref, "never")) {
                return false;
            }
            if (Intrinsics.areEqual(pref, "always")) {
                return true;
            }
            Object systemService = context.getSystemService("window");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.WindowManager");
            Display defaultDisplay = ((WindowManager) systemService).getDefaultDisplay();
            if (Intrinsics.areEqual(pref, "landscape")) {
                return defaultDisplay.getWidth() > defaultDisplay.getHeight();
            }
            defaultDisplay.getMetrics(LumiyaApp.displayMetrics);
            float yInches = LumiyaApp.displayMetrics.heightPixels / LumiyaApp.displayMetrics.ydpi;
            float xInches = LumiyaApp.displayMetrics.widthPixels / LumiyaApp.displayMetrics.xdpi;
            double diag = Math.sqrt((yInches * yInches) + (xInches * xInches));
            if (diag <= 6.5d || xInches < 5.0f) {
                return false;
            }
            float widthDp = defaultDisplay.getWidth() / LumiyaApp.displayMetrics.density;
            Debug.Printf("LumiyaApp: Display width in dp: %f, xInches %.1f, diag %.1f", Float.valueOf(widthDp), Float.valueOf(xInches), Double.valueOf(diag));
            return widthDp >= 1000.0f;
        }

        @JvmStatic
        public final void restartApp() {
            Object systemService = getContext().getSystemService(NotificationCompat.CATEGORY_ALARM);
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.AlarmManager");
            ((AlarmManager) systemService).set(1, System.currentTimeMillis() + ((long) 1000), PlatformCompat.getActivity(getContext(), 0, new Intent(getContext(), (Class<?>) LoginActivity.class), SLMoveEvents.AGENT_CONTROL_LBUTTON_DOWN));
            System.exit(0);
        }
    }
}
