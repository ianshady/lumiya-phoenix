package com.lumiyaviewer.lumiya.ui.accounts;
import android.content.SharedPreferences;
/* BUILD 9.71 test helper: same package as the store so
 * the package-private migrate() is reachable. Compiled
 * into test classes only, never the app. */
public final class CredentialMigrateHelper {
    public static boolean run(SharedPreferences def,
            SharedPreferences login,
            AccountCredentialStore store) {
        return AccountCredentialStore.migrate(def, login, store);
    }
}
