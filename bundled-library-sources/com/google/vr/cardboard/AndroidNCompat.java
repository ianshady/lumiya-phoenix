package com.google.vr.cardboard;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.Log;
import android.view.Window;
import java.lang.reflect.InvocationTargetException;
import java.util.Iterator;

/* JADX INFO: loaded from: classes19.dex */
public class AndroidNCompat {
    private static final String ACTION_VR_LISTENER_SETTINGS = "android.settings.VR_LISTENER_SETTINGS";
    private static final boolean DEBUG = false;
    private static final String DEFAULT_VR_MODE_CLASS = "com.google.vr.vrcore.common.VrCoreListenerService";
    private static final String DEFAULT_VR_MODE_PACKAGE = "com.google.vr.vrcore";
    private static final String ENABLED_VR_LISTENERS = "enabled_vr_listeners";
    public static final int FLAG_VR_MODE_ENABLE_FALLBACK = 1;
    public static final int NMR1_SDK_LEVEL = 25;
    public static final int N_SDK_LEVEL = 24;
    private static final int PACKAGE_NOT_ENABLED = -2;
    private static final int PACKAGE_NOT_PRESENT = -1;
    private static final int SUCCESS = 0;
    private static final String TAG = AndroidNCompat.class.getSimpleName();
    private static int sSdkLevelOverride = 0;

    private AndroidNCompat() {
    }

    private static int checkForVrCorePresence(Context context) {
        boolean z;
        Iterator<ApplicationInfo> it = context.getPackageManager().getInstalledApplications(0).iterator();
        while (true) {
            if (!it.hasNext()) {
                z = false;
                break;
            }
            if (it.next().packageName.equals("com.google.vr.vrcore")) {
                z = true;
                break;
            }
        }
        if (!z) {
            return -1;
        }
        String string = Settings.Secure.getString(context.getContentResolver(), ENABLED_VR_LISTENERS);
        return (string == null || !string.contains(new ComponentName("com.google.vr.vrcore", DEFAULT_VR_MODE_CLASS).flattenToString())) ? -2 : 0;
    }

    private static boolean handleVrCoreAbsence(final Context context, int i) {
        if (i == -1) {
            showWarningDialog(context, com.lumiyaviewer.lumiya.phoenix.R.string.dialog_vr_core_not_installed, com.lumiyaviewer.lumiya.phoenix.R.string.go_to_playstore_button, new DialogInterface.OnClickListener() { // from class: com.google.vr.cardboard.AndroidNCompat.1
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i2) {
                    Intent intent = new Intent("android.intent.action.VIEW");
                    intent.setData(Uri.parse("market://details?id=com.google.vr.vrcore"));
                    intent.setPackage("com.android.vending");
                    try {
                        context.startActivity(intent);
                    } catch (ActivityNotFoundException e) {
                        Log.e(AndroidNCompat.TAG, "Google Play Services is not installed, unable to download VrCore.");
                    }
                }
            });
            return false;
        }
        if (i != -2) {
            return true;
        }
        showWarningDialog(context, com.lumiyaviewer.lumiya.phoenix.R.string.dialog_vr_core_not_enabled, com.lumiyaviewer.lumiya.phoenix.R.string.go_to_vr_listeners_settings_button, new DialogInterface.OnClickListener() { // from class: com.google.vr.cardboard.AndroidNCompat.2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i2) {
                context.startActivity(new Intent(AndroidNCompat.ACTION_VR_LISTENER_SETTINGS));
            }
        });
        return false;
    }

    private static boolean isAtLeastN() {
        return true;
    }

    private static boolean isAtLeastNMR1() {
        if (sSdkLevelOverride >= 25) {
            return true;
        }
        "NMR1".equals(Build.VERSION.CODENAME);
        return true;
    }

    public static boolean isVrModeSupported(Context context) {
        return isAtLeastN() && context.getPackageManager().hasSystemFeature("android.software.vr.mode");
    }

    public static void setSdkLevelForTesting(int sdkLevelForTesting) {
        sSdkLevelOverride = sdkLevelForTesting;
    }

    public static boolean setSustainedPerformanceMode(Activity activity, boolean z) {
        if (!isAtLeastN()) {
            return false;
        }
        if (!((PowerManager) activity.getSystemService("power")).isSustainedPerformanceModeSupported()) {
            Log.d(TAG, "Sustained performance mode is not supported on this device.");
            return false;
        }
        Window window = activity.getWindow();
        if (window != null) {
            window.setSustainedPerformanceMode(z);
            return true;
        }
        Log.e(TAG, "Activity does not have a window");
        return false;
    }

    public static boolean setVrModeEnabled(Activity activity, boolean z) {
        return setVrModeEnabled(activity, z, 1);
    }

    public static boolean setVrModeEnabled(Activity activity, boolean z, int i) {
        if (!isVrModeSupported(activity)) {
            if (isAtLeastN()) {
                Log.d(TAG, "VR mode is not supported on this N device.");
            }
            return false;
        }
        try {
            activity.setVrModeEnabled(z, new ComponentName("com.google.vr.vrcore", DEFAULT_VR_MODE_CLASS));
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            String str = TAG;
            String valueOf = String.valueOf(e);
            Log.w(str, new StringBuilder(String.valueOf(valueOf).length() + 25).append("No VR service component: ").append(valueOf).toString());
            if ((i & 1) != 0 && handleVrCoreAbsence(activity, checkForVrCorePresence(activity))) {
                Log.w(TAG, "Failed to handle missing VrCore package.");
            }
            return false;
        } catch (UnsupportedOperationException e2) {
            String str2 = TAG;
            String valueOf2 = String.valueOf(e2);
            Log.w(str2, new StringBuilder(String.valueOf(valueOf2).length() + 23).append("Failed to set VR mode: ").append(valueOf2).toString());
            return false;
        }
    }

    public static void setVrThread(int vrThread) {
        Exception e2 = null;
        try {
            if (isAtLeastN()) {
                try {
                    ActivityManager.class.getMethod("setVrThread", Integer.TYPE).invoke(null, Integer.valueOf(vrThread));
                } catch (IllegalAccessException | RuntimeException | InvocationTargetException e) {
                    try {
                        String str = TAG;
                        String valueOf = String.valueOf(e);
                        Log.e(str, new StringBuilder(String.valueOf(valueOf).length() + 30).append("Failed to invoke setVrThread: ").append(valueOf).toString());
                    } catch (RuntimeException e4) {
                        e2 = e4;
                    }
                }
                return;
            }
            return;
        } catch (NoSuchMethodException e3) {
            e2 = e3;
        }
        if (isAtLeastNMR1()) {
            String str2 = TAG;
            String valueOf2 = String.valueOf(e2);
            Log.e(str2, new StringBuilder(String.valueOf(valueOf2).length() + 38).append("Failed to acquire setVrThread method: ").append(valueOf2).toString());
        } else {
            String str3 = TAG;
            String valueOf3 = String.valueOf(e2);
            Log.w(str3, new StringBuilder(String.valueOf(valueOf3).length() + 38).append("Failed to acquire setVrThread method: ").append(valueOf3).toString());
        }
    }

    private static void showWarningDialog(Context context, int i, int i2, DialogInterface.OnClickListener onClickListener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context, com.lumiyaviewer.lumiya.phoenix.R.style.GvrDialogTheme);
        builder.setMessage(i).setTitle(com.lumiyaviewer.lumiya.phoenix.R.string.dialog_title_warning).setPositiveButton(i2, onClickListener).setNegativeButton(com.lumiyaviewer.lumiya.phoenix.R.string.cancel_button, new DialogInterface.OnClickListener() { // from class: com.google.vr.cardboard.AndroidNCompat.3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
            }
        });
        builder.create().show();
    }
}
