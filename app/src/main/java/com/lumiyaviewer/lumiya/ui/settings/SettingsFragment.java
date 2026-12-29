package com.lumiyaviewer.lumiya.ui.settings;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Parcelable;
import android.os.StatFs;
import android.widget.ArrayAdapter;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.Preference;
import androidx.preference.ListPreference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import androidx.recyclerview.widget.RecyclerView;
import com.google.common.base.Objects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.LumiyaApp;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.common.DetailsActivity;
import com.lumiyaviewer.lumiya.ui.common.FragmentHasTitle;
import com.lumiyaviewer.lumiya.ui.media.NotificationSounds;
import com.lumiyaviewer.lumiya.ui.notify.NotificationChannels;
import com.lumiyaviewer.lumiya.utils.FileUtils;
import java.io.File;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;

/* JADX INFO: compiled from: SettingsFragment.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000R\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\b\u0016\u0018\u0000 #2\u00020\u00012\u00020\u0002:\u0002\"#B\u0005¢\u0006\u0002\u0010\u0003J\b\u0010\u0006\u001a\u00020\u0007H\u0002J\n\u0010\b\u001a\u0004\u0018\u00010\tH\u0016J\n\u0010\n\u001a\u0004\u0018\u00010\tH\u0016J\u0010\u0010\u000b\u001a\u00020\u00072\u0006\u0010\f\u001a\u00020\rH\u0003J\b\u0010\u000e\u001a\u00020\u0007H\u0002J\u0010\u0010\u000f\u001a\u00020\u00072\u0006\u0010\u0010\u001a\u00020\u0005H\u0002J\"\u0010\u0011\u001a\u00020\u00072\u0006\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0014\u001a\u00020\u00132\b\u0010\u0015\u001a\u0004\u0018\u00010\u0016H\u0017J\u001c\u0010\u0017\u001a\u00020\u00072\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\tH\u0016J\b\u0010\u001b\u001a\u00020\u0007H\u0016J\u0010\u0010\u001c\u001a\u00020\u001d2\u0006\u0010\u001e\u001a\u00020\u001fH\u0016J\b\u0010 \u001a\u00020\u0007H\u0016J\b\u0010!\u001a\u00020\u0007H\u0002R\u0010\u0010\u0004\u001a\u0004\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006$"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/SettingsFragment;", "Landroidx/preference/PreferenceFragmentCompat;", "Lcom/lumiyaviewer/lumiya/ui/common/FragmentHasTitle;", "()V", "requestedRingtonePreference", "Lcom/lumiyaviewer/lumiya/ui/settings/RingtonePreference;", "askForRestart", "", "getSubTitle", "", "getTitle", "handleCacheLocationPreference", "cacheLocationPreference", "Lcom/lumiyaviewer/lumiya/ui/settings/CacheLocationPreference;", "handleClearCachePreference", "handleRingtonePreference", "ringtonePreference", "onActivityResult", "requestCode", "", "resultCode", "intent", "Landroid/content/Intent;", "onCreatePreferences", "bundle", "Landroid/os/Bundle;", "str", "onDetach", "onPreferenceTreeClick", "", "preference", "Landroidx/preference/Preference;", "onStart", "updatePreferencesDisplay", "ClearCacheTask", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class SettingsFragment extends PreferenceFragmentCompat implements FragmentHasTitle {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String PREF_RESOURCE_KEY = "prefResourceId";
    private RingtonePreference requestedRingtonePreference;
    /* BUILD 9.96: cache-clear dialog lifetime. */
    private ClearCacheTask activeClearTask996;

    private boolean canShowDialog996() {
        if (!isAdded()) return false;
        android.app.Activity activity = getActivity();
        return activity != null && getContext() != null
                && !activity.isFinishing()
                && !activity.isDestroyed();
    }

    @Override
    public void onDestroyView() {
        ClearCacheTask task = this.activeClearTask996;
        if (task != null && task.progressDialog != null) {
            try {
                task.progressDialog.dismiss();
            } catch (Throwable ignored) {
            }
            task.progressDialog = null;
        }
        super.onDestroyView();
    }
    /* BUILD 9.68: friend picker loading/showing guard. */
    private boolean privacyFriendPickerActive;

    @JvmStatic
    public static Bundle makeSelection(int i) {
        return INSTANCE.makeSelection(i);
    }

    /* JADX INFO: compiled from: SettingsFragment.kt */
    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0080\u0004\u0018\u00002\u0014\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u0002\u0012\u0004\u0012\u00020\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0003J'\u0010\t\u001a\u0004\u0018\u00010\u00022\u0016\u0010\n\u001a\f\u0012\b\b\u0001\u0012\u0004\u0018\u00010\u00020\u000b\"\u0004\u0018\u00010\u0002H\u0014¢\u0006\u0002\u0010\fJ\b\u0010\r\u001a\u00020\u000eH\u0002J\u0012\u0010\u000f\u001a\u00020\u000e2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0002H\u0014J\b\u0010\u0011\u001a\u00020\u000eH\u0014R\u0016\u0010\u0004\u001a\n\u0012\u0004\u0012\u00020\u0006\u0018\u00010\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/SettingsFragment$ClearCacheTask;", "Landroid/os/AsyncTask;", "Ljava/lang/Void;", "(Lcom/lumiyaviewer/lumiya/ui/settings/SettingsFragment;)V", "cacheDirs", "Lcom/google/common/collect/ImmutableList;", "Ljava/io/File;", "progressDialog", "Landroid/app/ProgressDialog;", "doInBackground", "voidArr", "", "([Ljava/lang/Void;)Ljava/lang/Void;", "onCancelClearCache", "", "onPostExecute", "r2", "onPreExecute", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public final class ClearCacheTask extends AsyncTask<Void, Void, Void> {
        private ImmutableList<File> cacheDirs;
        private ProgressDialog progressDialog;

        public ClearCacheTask() {
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public Void doInBackground(Void... voidArr) {
            Intrinsics.checkNotNullParameter(voidArr, "voidArr");
            /* BUILD 9.75: texture scope only (tex2/textures/
               bitmaps/baker under every cache base); chat,
               inventory, mesh and database dirs untouched.
               Cancel is honoured between directories. */
            try {
                /* BUILD 9.100: epochs bumped and pending
                 * cancelled BEFORE the disk delete (9.99
                 * comment said first, code did it after,
                 * so an in-flight commit in the window
                 * resurrected its entry). */
                com.lumiyaviewer.lumiya.res.textures.TextureCache
                        .bumpAllRefreshEpochs();
                com.lumiyaviewer.lumiya.res.textures.TextureCache
                        .INSTANCE.getInstance().cancelAllPending();
                com.lumiyaviewer.lumiya.res.textures.TextureCache
                        .INSTANCE.getInstance()
                        .getTextureCompressedCache()
                        .cancelAllPending();
            } catch (Exception ignored) {}
            ImmutableList<File> immutableList = this.cacheDirs;
            if (immutableList != null) {
                CacheClearer.clearTextureDisk(immutableList,
                        new CacheClearer.CancelCheck() {
                    @Override public boolean isCancelled() {
                        return ClearCacheTask.this.isCancelled();
                    }
                });
            }
            try {
                com.lumiyaviewer.lumiya.res.textures.TextureCache
                        .INSTANCE.getInstance().clearAll();
                com.lumiyaviewer.lumiya.res.textures.TextureCache
                        .INSTANCE.getInstance()
                        .getTextureCompressedCache()
                        .clearAllFetchState();
            } catch (Exception ignored) {}
            return null;
        }

        private final void onCancelClearCache() {
            cancel(false);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.os.AsyncTask
        public void onPostExecute(Void r2) {
            ProgressDialog progressDialog = this.progressDialog;
            if (progressDialog != null) {
                try {
                    progressDialog.dismiss();
                } catch (Throwable ignored) {
                }
                this.progressDialog = null;
            }
            if (SettingsFragment.this.activeClearTask996 == this) {
                SettingsFragment.this.activeClearTask996 = null;
            }
            if (!SettingsFragment.this.canShowDialog996()) {
                return;
            }
            SettingsFragment.this.privacyToast(
                    "Texture cache cleared");
            if (GlobalOptions.INSTANCE.getInstance().isCacheDirUsed()) {
                SettingsFragment.this.askForRestart();
            }
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            this.cacheDirs = GlobalOptions.INSTANCE.getInstance().getAvailableCacheDirs();
            SettingsFragment.this.activeClearTask996 = this;
            if (!SettingsFragment.this.canShowDialog996()) {
                return;
            }
            this.progressDialog = ProgressDialog.show(SettingsFragment.this.getContext(), null, SettingsFragment.this.getString(R.string.clearing_cache), true, true, new DialogInterface.OnCancelListener() { // from class: com.lumiyaviewer.lumiya.ui.settings.SettingsFragment$ClearCacheTask$$ExternalSyntheticLambda0
                @Override // android.content.DialogInterface.OnCancelListener
                public final void onCancel(DialogInterface dialogInterface) {
                    SettingsFragment.ClearCacheTask.onPreExecute$lambda$0(ClearCacheTask.this, dialogInterface);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onPreExecute$lambda$0(ClearCacheTask this$0, DialogInterface it) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.onCancelClearCache();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void askForRestart() {
        if (!canShowDialog996()) {
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage(R.string.restart_after_changing_cache_location);
        builder.setCancelable(true);
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.settings.SettingsFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.settings.SettingsFragment$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsFragment.askForRestart$lambda$1(dialogInterface, i);
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void askForRestart$lambda$1(DialogInterface dialogInterface, int i) {
        dialogInterface.dismiss();
        LumiyaApp.INSTANCE.restartApp();
    }

    private final void handleCacheLocationPreference(final CacheLocationPreference cacheLocationPreference) {
        int selectedIndex = -1;
        final ImmutableList<File> availableCacheDirs = GlobalOptions.INSTANCE.getInstance().getAvailableCacheDirs();
        final File baseCacheDir = GlobalOptions.INSTANCE.getInstance().getBaseCacheDir();
        int size = availableCacheDirs.size();
        String[] strArr = new String[size];
        for (int i = 0; i < size; i++) {
            strArr[i] = "";
        }
        int size2 = availableCacheDirs.size();
        for (int i2 = 0; i2 < size2; i2++) {
            if (Objects.equal(availableCacheDirs.get(i2), baseCacheDir)) {
                selectedIndex = i2;
            }
            StatFs statFs = new StatFs(availableCacheDirs.get(i2).getAbsolutePath());
            long freeBytes = statFs.getBlockSizeLong() * statFs.getAvailableBlocksLong();
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            CacheLocationPreference.Companion companion = CacheLocationPreference.INSTANCE;
            String absolutePath = availableCacheDirs.get(i2).getAbsolutePath();
            Intrinsics.checkNotNullExpressionValue(absolutePath, "getAbsolutePath(...)");
            String str = String.format("%s (%.1f Gb free)", Arrays.copyOf(new Object[]{companion.makeDisplayableCacheLocation(absolutePath), Float.valueOf(freeBytes / 1.07374182E9f)}, 2));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            strArr[i2] = str;
        }
        ArrayAdapter arrayAdapter = new ArrayAdapter(requireContext(), android.R.layout.select_dialog_singlechoice, strArr);
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(R.string.select_cache_location);
        builder.setSingleChoiceItems(arrayAdapter, selectedIndex, new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.settings.SettingsFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i3) {
                SettingsFragment.handleCacheLocationPreference$lambda$2(availableCacheDirs, cacheLocationPreference, SettingsFragment.this, baseCacheDir, dialogInterface, i3);
            }
        });
        builder.setCancelable(true);
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    public static final void handleCacheLocationPreference$lambda$2(ImmutableList availableCacheDirs, CacheLocationPreference cacheLocationPreference, SettingsFragment this$0, File $baseCacheDir, DialogInterface dialogInterface, int i4) {
        Intrinsics.checkNotNullParameter(availableCacheDirs, "$availableCacheDirs");
        Intrinsics.checkNotNullParameter(cacheLocationPreference, "$cacheLocationPreference");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        File newDir = new File(((File) availableCacheDirs.get(i4)).toString());
        SharedPreferences sharedPreferences = cacheLocationPreference.getSharedPreferences();
        Intrinsics.checkNotNull(sharedPreferences);
        SharedPreferences.Editor edit = sharedPreferences.edit();
        edit.putString(cacheLocationPreference.getKey(), ((File) availableCacheDirs.get(i4)).toString());
        edit.commit();
        dialogInterface.dismiss();
        this$0.updatePreferencesDisplay();
        if (!Objects.equal($baseCacheDir, newDir) && GlobalOptions.INSTANCE.getInstance().isCacheDirUsed()) {
            this$0.askForRestart();
        }
    }

    /* BUILD 9.75: split cache. Each row clears only its
       own category; backup exports chat/IM read-only. */
    private final void handleClearCachePreference(String key) {
        final CacheClearer.Kind kind = CacheClearer.kindForKey(key);
        /* BUILD 9.186: Clear memory now (RAM only). */
        if (kind == CacheClearer.Kind.MEMORY) {
            confirmClearMemory9186();
            return;
        }
        if (kind == CacheClearer.Kind.BACKUP) {
            confirmChatBackup();
            return;
        }
        if (kind == CacheClearer.Kind.CHAT
                || kind == CacheClearer.Kind.INVENTORY) {
            if (currentUserManager() == null) {
                privacyToast("Sign in first, then clear this cache");
                return;
            }
        }
        String message;
        if (kind == CacheClearer.Kind.TEXTURE) {
            message = "Clear texture cache only? Downloaded "
                    + "and decoded textures (including ETC2/ASTC "
                    + "copies) will be deleted and refetched as "
                    + "needed. Chat, inventory and mesh caches "
                    + "are not touched.";
        } else if (kind == CacheClearer.Kind.CHAT) {
            message = "Clear chat / IM history for the signed-in "
                    + "account? Local chat, IMs, group and "
                    + "conference history stored on this device "
                    + "will be deleted. Conversations, friends, "
                    + "mute list and settings stay. History not "
                    + "yet synced to Google Drive will be lost. "
                    + "Back up first if you want a copy.";
        } else if (kind == CacheClearer.Kind.INVENTORY) {
            message = "Clear inventory cache for the signed-in "
                    + "account? Your inventory itself is safe on "
                    + "the server; folders will refetch after "
                    + "restart and sign-in.";
        } else {
            message = "Clear texture cache only? Chat and "
                    + "inventory caches are not touched.";
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage(message);
        builder.setCancelable(true);
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                d.cancel();
            }
        });
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                d.dismiss();
                runCacheClear(kind);
            }
        });
        builder.create().show();
    }

    /* BUILD 9.186: manual Clear memory. RAM only:
     * reclaimable in-memory caches are dropped and
     * reload as needed; settings, credentials,
     * inventory, chat and the disk caches below are
     * untouched, and you stay signed in / in-world. */
    private void confirmClearMemory9186() {
        AlertDialog.Builder builder =
                new AlertDialog.Builder(getContext());
        builder.setMessage("Clear memory now? This frees "
                + "RAM only: downloaded textures and other "
                + "reclaimable in-memory caches are dropped "
                + "and reload as needed, so textures may "
                + "briefly reload. Nothing is deleted: "
                + "settings, saved logins, inventory, chat "
                + "history and the storage caches below all "
                + "stay, and you stay signed in and in-world.");
        builder.setCancelable(true);
        builder.setNegativeButton("No",
                new DialogInterface.OnClickListener() {
            @Override public void onClick(
                    DialogInterface d, int i) {
                d.cancel();
            }
        });
        builder.setPositiveButton("Clear memory",
                new DialogInterface.OnClickListener() {
            @Override public void onClick(
                    DialogInterface d, int i) {
                d.dismiss();
                new Thread(new Runnable() {
                    @Override public void run() {
                        long[] r = com.lumiyaviewer.lumiya
                                .render.Perf9186
                                .clearMemory9186(false);
                        if (r == null) {
                            postToast("Memory clear already "
                                    + "running");
                        } else {
                            postToast("Memory cleared: heap "
                                    + (r[0] / 1048576L)
                                    + " MB -> "
                                    + (r[1] / 1048576L)
                                    + " MB");
                        }
                    }
                }, "clear-memory-9186").start();
            }
        });
        builder.create().show();
    }

    private com.lumiyaviewer.lumiya.slproto.users.manager.UserManager
            currentUserManager() {
        if (getActivity() == null) return null;
        return com.lumiyaviewer.lumiya.ui.common.ActivityUtils
                .getUserManager(getActivity().getIntent());
    }

    private void runCacheClear(CacheClearer.Kind kind) {
        if (kind == CacheClearer.Kind.CHAT) {
            com.lumiyaviewer.lumiya.slproto.users.manager.UserManager um =
                    currentUserManager();
            if (um == null) {
                privacyToast("Sign in first, then clear this cache");
                return;
            }
            um.getChatterList().getActiveChattersManager()
                    .clearAllChatHistory(new Runnable() {
                @Override public void run() {
                    postToast("Chat / IM cache cleared");
                }
            });
        } else if (kind == CacheClearer.Kind.INVENTORY) {
            final com.lumiyaviewer.lumiya.slproto.users.manager.UserManager um =
                    currentUserManager();
            if (um == null) {
                privacyToast("Sign in first, then clear this cache");
                return;
            }
            um.getInventoryManager().getExecutor().execute(new Runnable() {
                @Override public void run() {
                    boolean ok = true;
                    try {
                        um.getInventoryManager().getDatabase()
                                .clearAllEntries();
                    } catch (Exception e) {
                        ok = false;
                    }
                    final boolean done = ok;
                    new android.os.Handler(
                            android.os.Looper.getMainLooper())
                            .post(new Runnable() {
                        @Override public void run() {
                            privacyToast(done
                                    ? "Inventory cache cleared"
                                    : "Inventory cache clear failed");
                            if (done) askForRestart();
                        }
                    });
                }
            });
        } else {
            new ClearCacheTask().execute(new Void[0]);
        }
    }

    private void postToast(final String message) {
        new android.os.Handler(android.os.Looper.getMainLooper())
                .post(new Runnable() {
            @Override public void run() { privacyToast(message); }
        });
    }

    private void confirmChatBackup() {
        if (currentUserManager() == null) {
            privacyToast("Sign in first, then back up chat / IM");
            return;
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage("Back up chat / IM conversations for "
                + "the signed-in account? A readable text file "
                + "with local chat, IMs, group and conference "
                + "history will be written to Downloads/Lumiya. "
                + "Nothing is uploaded or deleted.");
        builder.setCancelable(true);
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                d.cancel();
            }
        });
        builder.setPositiveButton("Back up",
                new DialogInterface.OnClickListener() {
            @Override public void onClick(DialogInterface d, int i) {
                d.dismiss();
                runChatBackup();
            }
        });
        builder.create().show();
    }

    private void runChatBackup() {
        final com.lumiyaviewer.lumiya.slproto.users.manager.UserManager um =
                currentUserManager();
        final Context ctx = getContext();
        if (um == null || ctx == null) {
            privacyToast("Sign in first, then back up chat / IM");
            return;
        }
        privacyToast("Backing up chat / IM...");
        um.getDatabaseExecutor().execute(new Runnable() {
            @Override public void run() {
                String result;
                try {
                    java.util.List<com.lumiyaviewer.lumiya.dao.ChatMessage>
                            messages = um.getChatMessageDao().loadAll();
                    java.util.List<com.lumiyaviewer.lumiya.dao.Chatter>
                            chatters = um.getChatterDao().loadAll();
                    java.util.Map<java.util.UUID, String> names =
                            new java.util.HashMap<java.util.UUID, String>();
                    for (com.lumiyaviewer.lumiya.dao.UserName un
                            : um.getDaoSession().getUserNameDao()
                                    .loadAll()) {
                        String n = un.getDisplayName();
                        if (n == null || n.length() == 0) {
                            n = un.getUserName();
                        }
                        if (un.getUuid() != null && n != null) {
                            names.put(un.getUuid(), n);
                        }
                    }
                    String account = names.get(um.getUserID());
                    if (account == null) {
                        account = String.valueOf(um.getUserID());
                    }
                    String text = CacheClearer.formatBackup(messages,
                            chatters, names, account,
                            new java.util.Date());
                    String stamp = new java.text.SimpleDateFormat(
                            "yyyyMMdd-HHmmss", java.util.Locale.US)
                            .format(new java.util.Date());
                    String fileName = "lumiya-chat-backup-"
                            + CacheClearer.sanitizeFileName(account)
                            + "-" + stamp + ".txt";
                    result = writeBackupFile(ctx, fileName, text);
                } catch (Exception e) {
                    result = null;
                }
                postToast(result == null
                        ? "Chat / IM backup failed"
                        : "Chat / IM backup saved: " + result);
            }
        });
    }

    /* MediaStore Downloads on API 29+ (no permission);
       app-specific external Downloads below that. */
    private String writeBackupFile(Context ctx, String fileName,
            String text) throws Exception {
        byte[] bytes = text.getBytes("UTF-8");
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            android.content.ContentValues values =
                    new android.content.ContentValues();
            values.put(android.provider.MediaStore.Downloads.DISPLAY_NAME,
                    fileName);
            values.put(android.provider.MediaStore.Downloads.MIME_TYPE,
                    "text/plain");
            values.put(android.provider.MediaStore.Downloads.RELATIVE_PATH,
                    android.os.Environment.DIRECTORY_DOWNLOADS
                            + "/Lumiya");
            values.put(android.provider.MediaStore.Downloads.IS_PENDING, 1);
            android.net.Uri uri = ctx.getContentResolver().insert(
                    android.provider.MediaStore.Downloads
                            .EXTERNAL_CONTENT_URI, values);
            if (uri == null) return null;
            java.io.OutputStream out =
                    ctx.getContentResolver().openOutputStream(uri);
            if (out == null) return null;
            try { out.write(bytes); } finally { out.close(); }
            values.clear();
            values.put(android.provider.MediaStore.Downloads.IS_PENDING, 0);
            ctx.getContentResolver().update(uri, values, null, null);
            return "Downloads/Lumiya/" + fileName;
        }
        File dir = ctx.getExternalFilesDir(
                android.os.Environment.DIRECTORY_DOWNLOADS);
        if (dir == null) dir = ctx.getFilesDir();
        File lumiya = new File(dir, "Lumiya");
        if (!lumiya.isDirectory()) lumiya.mkdirs();
        File file = new File(lumiya, fileName);
        java.io.FileOutputStream out = new java.io.FileOutputStream(file);
        try { out.write(bytes); } finally { out.close(); }
        return file.getAbsolutePath();
    }

    private final void handleRingtonePreference(RingtonePreference ringtonePreference) {
        Intent intent = new Intent("android.intent.action.RINGTONE_PICKER");
        intent.putExtra("android.intent.extra.ringtone.TYPE", 2);
        intent.putExtra("android.intent.extra.ringtone.SHOW_DEFAULT", true);
        intent.putExtra("android.intent.extra.ringtone.SHOW_SILENT", true);
        intent.putExtra("android.intent.extra.ringtone.DEFAULT_URI", NotificationSounds.INSTANCE.getResourceUri(ringtonePreference.getDefaultRawResource()));
        SharedPreferences sharedPreferences = ringtonePreference.getSharedPreferences();
        String string = sharedPreferences != null ? sharedPreferences.getString(ringtonePreference.getKey(), null) : null;
        if (string == null) {
            intent.putExtra("android.intent.extra.ringtone.EXISTING_URI", NotificationSounds.INSTANCE.getResourceUri(ringtonePreference.getDefaultRawResource()));
        } else {
            if (!(string.length() == 0)) {
                intent.putExtra("android.intent.extra.ringtone.EXISTING_URI", Uri.parse(string));
            } else {
                intent.putExtra("android.intent.extra.ringtone.EXISTING_URI", (Parcelable) null);
            }
        }
        this.requestedRingtonePreference = ringtonePreference;
        startActivityForResult(intent, 2);
    }

    private final void updatePreferencesDisplay() {
        RecyclerView.Adapter adapter;
        RecyclerView listView = getListView();
        if (listView == null || (adapter = listView.getAdapter()) == null) {
            return;
        }
        adapter.notifyDataSetChanged();
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentHasTitle
    public String getSubTitle() {
        return null;
    }

    @Override // com.lumiyaviewer.lumiya.ui.common.FragmentHasTitle
    public String getTitle() {
        CharSequence title;
        PreferenceScreen preferenceScreen = getPreferenceScreen();
        if (preferenceScreen == null || (title = preferenceScreen.getTitle()) == null) {
            return null;
        }
        return title.toString();
    }

    @Override // androidx.fragment.app.Fragment
    public void onActivityResult(int requestCode, int resultCode, Intent intent) {
        String uriString;
        if (requestCode != 2 || resultCode != -1 || intent == null || this.requestedRingtonePreference == null) {
            if (requestCode == 11) {
                updatePreferencesDisplay();
                return;
            } else {
                super.onActivityResult(requestCode, resultCode, intent);
                return;
            }
        }
        Uri uri = (Uri) intent.getParcelableExtra("android.intent.extra.ringtone.PICKED_URI");
        if (uri == null || (uriString = uri.toString()) == null) {
            uriString = "";
        }
        RingtonePreference ringtonePreference = this.requestedRingtonePreference;
        Intrinsics.checkNotNull(ringtonePreference);
        SharedPreferences sharedPreferences = ringtonePreference.getSharedPreferences();
        Intrinsics.checkNotNull(sharedPreferences);
        SharedPreferences.Editor edit = sharedPreferences.edit();
        RingtonePreference ringtonePreference2 = this.requestedRingtonePreference;
        Intrinsics.checkNotNull(ringtonePreference2);
        edit.putString(ringtonePreference2.getKey(), uriString);
        edit.commit();
        updatePreferencesDisplay();
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        addPreferencesFromResource(requireArguments().getInt(PREF_RESOURCE_KEY));
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).onFragmentTitleUpdated();
        }
        // Build 9.55: GUI fade-out delay (Appearance page
        // only, identified by the theme preference).
        // Persisted gui_fade_delay_seconds, up to 10 min.
        if (findPreference("theme") != null
                && findPreference("gui_fade_delay_seconds")
                        == null) {
            ListPreference fade = new ListPreference(
                    requireContext());
            fade.setKey("gui_fade_delay_seconds");
            fade.setTitle("GUI fade-out delay");
            fade.setSummary("%s");
            fade.setDialogTitle("GUI fade-out delay");
            fade.setEntries(new CharSequence[] {
                    "5 seconds", "7.5 seconds (default)",
                    "10 seconds", "15 seconds", "30 seconds",
                    "1 minute", "2 minutes", "5 minutes",
                    "10 minutes"});
            fade.setEntryValues(new CharSequence[] {
                    "5", "7.5", "10", "15", "30", "60",
                    "120", "300", "600"});
            fade.setDefaultValue("7.5");
            /* BUILD 9.171: settings tidy-up -- the
             * fade row joins the Appearance page's
             * first category instead of floating
             * below it. Key/default unchanged. */
            androidx.preference.Preference first9171 =
                    getPreferenceScreen()
                            .getPreferenceCount() > 0
                    ? getPreferenceScreen()
                            .getPreference(0) : null;
            if (first9171 instanceof
                    androidx.preference
                            .PreferenceCategory) {
                ((androidx.preference
                        .PreferenceCategory) first9171)
                        .addPreference(fade);
            } else {
                getPreferenceScreen()
                        .addPreference(fade);
            }
        }
        /* BUILD 9.67: Privacy proximity alarm page. */
        if (findPreference("privacy_alarm_add") != null) {
            wirePrivacyAlarmPreferences();
        }
        wireAdaptiveControlledPreferences();
        wireImpostorPreferences9143();
        wireFarProxyPreferences9161();
        Preference soundOnNotify = findPreference("soundOnNotify");
        if (soundOnNotify != null) {
            soundOnNotify.setVisible(!NotificationChannels.INSTANCE.getInstance().areNotificationsSystemControlled());
        }
    }


    /* BUILD 9.88: while Adaptive graphics is on, the settings it
     * controls dynamically are disabled/unchangeable (greyed) on
     * every settings page. BUILD 9.94: visible avatars (3-16)
     * are controlled and greyed; the LOD setting is not. Turning
     * Adaptive off re-enables them with user values intact. */
    private static final String[] ADAPTIVE_CONTROLLED_KEYS = {
            "gl_render_scale", "drawDistance", "gl_texture_size",
            "high_quality_textures", "compressed_textures",
            "gl_materials", "mesh_rendering", "max_particle_count",
            "terrain_textures", "hover_text", "avatarCountLimit",
            "gl_glow_strength", "avatar_physics",
            "avatar_physics_strength", "fxaa_enable", "clouds_enable",
            "gl_dynamic_lighting", "gl_shadows"};

    private void applyAdaptiveControlledEnabled(boolean adaptiveOn) {
        /* BUILD 9.96: gl_texture_compression is no longer
         * in the controlled list (Adaptive never touches
         * the ASTC/ETC2 selector). Physics strength also
         * honours its avatar_physics dependency, which
         * setEnabled was overriding. */
        boolean physicsOn996 = true;
        try {
            android.content.Context ctx = getContext();
            if (ctx != null) {
                physicsOn996 = android.preference.PreferenceManager
                        .getDefaultSharedPreferences(ctx)
                        .getBoolean("avatar_physics", true);
            }
        } catch (Throwable ignored) {
        }
        for (String key : ADAPTIVE_CONTROLLED_KEYS) {
            Preference pref = findPreference(key);
            if (pref != null) {
                if ("avatar_physics_strength".equals(key)) {
                    pref.setEnabled(!adaptiveOn && physicsOn996);
                } else {
                    pref.setEnabled(!adaptiveOn);
                }
            }
        }
        updateAdaptiveSummaries(adaptiveOn);
    }

    /* BUILD 9.89: show the EFFECTIVE Adaptive values, not only the
     * stored user values (9.88 greyed rows but summaries never
     * changed, and opening Settings reset the level). Level is
     * retained across navigation and published by the world tick. */
    private void updateAdaptiveSummaries(boolean adaptiveOn) {
        SharedPreferences prefs = android.preference.PreferenceManager
                .getDefaultSharedPreferences(requireContext());
        int lvl = adaptiveOn
                ? com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.publishedLevel : 0;
        Preference adaptive = findPreference("gl_adaptive_graphics");
        if (adaptive != null) {
            adaptive.setSummary(adaptiveOn
                    ? "On - level " + lvl + " of 4 (FPS "
                        + Math.round(com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.publishedFps)
                        + " / target "
                        + Math.round(com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.publishedTarget)
                        + "); avatars " + com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.publishedAvatars + " (3-16), LOD not controlled"
                    : "When busy areas slow down, dynamically grade resolution, texture size, draw distance and full avatars (3-16, rest impostors) by FPS (draw distance capped 10-512 m; LOD not controlled)");
        }
        if (!adaptiveOn) {
            restoreAdaptiveSummaries996();
            String[] keys = {"gl_render_scale", "drawDistance", "gl_texture_size"};
            for (String key : keys) {
                Preference pref = findPreference(key);
                if (pref instanceof ListPreference) {
                    pref.setSummary("%s");
                }
            }
            Preference avatarPref = findPreference("avatarCountLimit");
            if (avatarPref != null) {
                avatarPref.setSummary("%s full avatars, largest on screen first (you count; picked avatar always full; past the limit clothed impostors, never naked)");
            }
            Preference dynPref = findPreference("gl_dynamic_lighting");
            if (dynPref != null) {
                dynPref.setSummary("Light from local light prims (lamps, club lights). Advanced rendering only");
            }
            Preference shadowPref = findPreference("gl_shadows");
            if (shadowPref != null) {
                shadowPref.setSummary("Sun shadows around you. Advanced rendering only; may cost FPS and add heat");
            }
            return;
        }
        int userScale = parsePrefInt(prefs, "gl_render_scale", 75);
        int userDraw = parsePrefInt(prefs, "drawDistance", 20);
        int userTex = parsePrefInt(prefs, "gl_texture_size", 512);
        setAdaptiveSummary("gl_render_scale", "Adaptive level " + lvl
                + " - now " + com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.renderScaleFor(userScale, lvl)
                + "% (your setting " + userScale + "%)");
        setAdaptiveSummary("drawDistance", "Adaptive level " + lvl
                + " - now " + com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.drawDistanceFor(userDraw, lvl)
                + " m (your setting " + userDraw + " m)");
        setAdaptiveSummary("gl_texture_size", "Adaptive level " + lvl
                + " - now " + com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.textureCapFor(userTex, lvl)
                + " for newly loaded textures (your setting " + userTex + ")");
        int userAvatars = parsePrefInt(prefs, "avatarCountLimit", 5);
        setAdaptiveSummary("avatarCountLimit", "Adaptive level " + lvl
                + " - now " + com.lumiyaviewer.lumiya.ui.render.AdaptiveGraphics.avatarLimitFor(userAvatars, lvl)
                + " full avatars (your setting " + userAvatars + ")");
        boolean userDyn = prefs.getBoolean("gl_dynamic_lighting", false);
        setAdaptiveSummary("gl_dynamic_lighting", "Adaptive level " + lvl
                + " - now " + (!userDyn ? "off (your setting off)"
                    : lvl >= 3 ? "off (your setting on)"
                    : lvl >= 2 ? "on, max 3 local lights (your setting on)"
                    : "on, max 6 local lights (your setting on)"));
        boolean userShadows = prefs.getBoolean("gl_shadows", false);
        setAdaptiveSummary("gl_shadows", "Adaptive level " + lvl
                + " - now " + (!userShadows ? "off (your setting off)"
                    : lvl >= 2 ? "off (your setting on)"
                    : lvl >= 1 ? "on, 512 shadow map (your setting on)"
                    : "on, 1024 shadow map (your setting on)"));
        /* BUILD 9.96: effective-state summaries for the
         * remaining Adaptive-controlled keys (mirrors
         * GlobalOptions.applyAdaptiveLevel exactly). */
        String pfx = "Adaptive level " + lvl + " - now ";
        setAdaptiveSummary("compressed_textures",
                pfx + "on (forced while Adaptive is on)");
        setAdaptiveSummary("clouds_enable", pfx
                + (lvl >= 1 ? "off" : "your setting"));
        setAdaptiveSummary("max_particle_count", pfx
                + (lvl >= 4 ? "at most 256"
                    : lvl >= 3 ? "at most 512"
                    : lvl >= 2 ? "at most 1024"
                    : lvl >= 1 ? "at most 2048" : "your setting"));
        setAdaptiveSummary("mesh_rendering", pfx
                + (lvl >= 3 ? "lowest"
                    : lvl >= 2 ? "at most low"
                    : lvl >= 1 ? "at most medium"
                    : "your setting"));
        setAdaptiveSummary("gl_glow_strength", pfx
                + (lvl >= 2 ? "off"
                    : lvl >= 1 ? "at most low" : "your setting"));
        setAdaptiveSummary("gl_materials", pfx
                + (lvl >= 2 ? "off" : "your setting"));
        setAdaptiveSummary("fxaa_enable", pfx
                + (lvl >= 2 ? "off" : "your setting"));
        setAdaptiveSummary("high_quality_textures", pfx
                + (lvl >= 3 ? "off" : "your setting"));
        setAdaptiveSummary("avatar_physics", pfx
                + (lvl >= 3 ? "off" : "your setting"));
        setAdaptiveSummary("avatar_physics_strength", pfx
                + (lvl >= 3 ? "zero" : "your setting"));
        setAdaptiveSummary("terrain_textures", pfx
                + (lvl >= 3 ? "off" : "your setting"));
        setAdaptiveSummary("hover_text", pfx
                + (lvl >= 4 ? "off" : "your setting"));
    }
    private int parsePrefInt(SharedPreferences prefs, String key, int def) {
        try { return Integer.parseInt(prefs.getString(key, String.valueOf(def))); }
        catch (Throwable t) { return def; }
    }
    /* BUILD 9.96: original summaries captured before
     * the first Adaptive overwrite, restored when
     * Adaptive turns off (the other controlled keys
     * previously kept stale text / never showed their
     * effective state). */
    private final java.util.Map<String, CharSequence>
            origSummaries996 = new java.util.HashMap<>();

    private void restoreAdaptiveSummaries996() {
        for (java.util.Map.Entry<String, CharSequence> e
                : origSummaries996.entrySet()) {
            Preference pref = findPreference(e.getKey());
            if (pref != null) {
                /* List summaries are "%s" in XML; the
                 * captured text was already formatted. */
                pref.setSummary(pref instanceof ListPreference
                        ? "%s" : e.getValue());
            }
        }
        origSummaries996.clear();
    }

    private void setAdaptiveSummary(String key, String summary) {
        Preference pref = findPreference(key);
        if (pref != null) {
            if (!origSummaries996.containsKey(key)) {
                origSummaries996.put(key, pref.getSummary());
            }
            /* BUILD 9.90: ListPreference.getSummary() runs
             * String.format(summary, entry); the 9.89 render-scale
             * summary's bare "%" threw UnknownFormatConversion-
             * Exception and crashed opening Performance options
             * with Adaptive on. Escape % for list preferences. */
            if (pref instanceof ListPreference
                    || pref instanceof FriendlyEditTextPreference) {
                summary = summary.replace("%", "%%");
            }
            pref.setSummary(summary);
        }
    }

    /* BUILD 9.143: Avatar impostors page (its own
     * menu area). Grey out combinations that cannot
     * apply: everything rule-shaped while impostors
     * are off; close/middle/far rows while distance
     * rules are off (fixed resolution applies);
     * fixed row while distance rules are on; middle
     * rows until the middle rule is added. Stored
     * 9.142 resolutions (32 px increments) snap to
     * the nearest 32/64/128/256/512 step in place,
     * so the selectors always show a real step.
     * Distance ordering itself is enforced by the
     * Perf9143 seam (far never inside close, middle
     * clamped between), stated in the summaries. */
    private void wireImpostorPreferences9143() {
        if (findPreference("gl_impostor_distance_steps")
                == null) {
            return;
        }
        SharedPreferences prefs = android.preference
                .PreferenceManager
                .getDefaultSharedPreferences(
                        requireContext());
        String[] resKeys = {
                "gl_impostor_close_resolution",
                "gl_impostor_mid_resolution",
                "gl_impostor_far_resolution",
                "gl_impostor_fixed_resolution"};
        for (String key : resKeys) {
            Preference pref = findPreference(key);
            if (pref instanceof ListPreference) {
                String stored = prefs.getString(key, null);
                if (stored != null) {
                    int snapped = com.lumiyaviewer.lumiya
                            .render.Perf9143
                            .snapResolution9143(
                                    parsePrefInt(prefs, key,
                                            128));
                    if (!String.valueOf(snapped)
                            .equals(stored)) {
                        ((ListPreference) pref).setValue(
                                String.valueOf(snapped));
                    }
                }
            }
        }
        applyImpostorEnabled9143(
                prefs.getBoolean("gl_avatar_simplified",
                        true),
                prefs.getBoolean(
                        "gl_impostor_distance_steps", true),
                prefs.getBoolean("gl_impostor_mid_enabled",
                        false));
        String[] toggles = {"gl_avatar_simplified",
                "gl_impostor_distance_steps",
                "gl_impostor_mid_enabled"};
        for (String key : toggles) {
            Preference pref = findPreference(key);
            if (pref != null) {
                final String toggleKey = key;
                pref.setOnPreferenceChangeListener(
                        new Preference
                                .OnPreferenceChangeListener() {
                    @Override
                    public boolean onPreferenceChange(
                            Preference preference,
                            Object newValue) {
                        SharedPreferences p2 = android
                                .preference
                                .PreferenceManager
                                .getDefaultSharedPreferences(
                                        requireContext());
                        boolean impostors = p2.getBoolean(
                                "gl_avatar_simplified",
                                true);
                        boolean steps = p2.getBoolean(
                                "gl_impostor_distance_steps",
                                true);
                        boolean mid = p2.getBoolean(
                                "gl_impostor_mid_enabled",
                                false);
                        boolean v = Boolean.TRUE
                                .equals(newValue);
                        if ("gl_avatar_simplified"
                                .equals(toggleKey)) {
                            impostors = v;
                        } else if (
                                "gl_impostor_distance_steps"
                                        .equals(toggleKey)) {
                            steps = v;
                        } else {
                            mid = v;
                        }
                        applyImpostorEnabled9143(
                                impostors, steps, mid);
                        return true;
                    }
                });
            }
        }
    }

    private void applyImpostorEnabled9143(
            boolean impostorsOn, boolean stepsOn,
            boolean midOn) {
        setImpostorRowEnabled9143(
                "gl_impostor_distance_steps", impostorsOn);
        String[] ruleKeys = {
                "gl_impostor_close_distance",
                "gl_impostor_close_resolution",
                "gl_impostor_far_distance",
                "gl_impostor_far_resolution",
                "gl_impostor_mid_enabled"};
        for (String key : ruleKeys) {
            setImpostorRowEnabled9143(key,
                    impostorsOn && stepsOn);
        }
        setImpostorRowEnabled9143(
                "gl_impostor_mid_distance",
                impostorsOn && stepsOn && midOn);
        setImpostorRowEnabled9143(
                "gl_impostor_mid_resolution",
                impostorsOn && stepsOn && midOn);
        setImpostorRowEnabled9143(
                "gl_impostor_fixed_resolution",
                impostorsOn && !stepsOn);
    }

    private void setImpostorRowEnabled9143(
            String key, boolean enabled) {
        Preference pref = findPreference(key);
        if (pref != null) {
            pref.setEnabled(enabled);
        }
    }

    /* BUILD 9.161: Far object proxy page, one
     * distance rule greyed while off (default
     * off). Applies live via GlobalOptions. */
    private void wireFarProxyPreferences9161() {
        if (findPreference("gl_far_proxy") == null) {
            return;
        }
        SharedPreferences prefs = android.preference
                .PreferenceManager
                .getDefaultSharedPreferences(
                        requireContext());
        setImpostorRowEnabled9143(
                "gl_far_proxy_distance",
                prefs.getBoolean("gl_far_proxy", false));
        Preference toggle =
                findPreference("gl_far_proxy");
        if (toggle != null) {
            toggle.setOnPreferenceChangeListener(
                    new Preference
                            .OnPreferenceChangeListener() {
                @Override
                public boolean onPreferenceChange(
                        Preference preference,
                        Object newValue) {
                    setImpostorRowEnabled9143(
                            "gl_far_proxy_distance",
                            Boolean.TRUE.equals(newValue));
                    return true;
                }
            });
        }
    }

    private void wireAdaptiveControlledPreferences() {
        boolean on = android.preference.PreferenceManager
                .getDefaultSharedPreferences(requireContext())
                .getBoolean("gl_adaptive_graphics", false);
        applyAdaptiveControlledEnabled(on);
        Preference adaptive = findPreference("gl_adaptive_graphics");
        if (adaptive != null) {
            adaptive.setOnPreferenceChangeListener(
                    new Preference.OnPreferenceChangeListener() {
                        @Override
                        public boolean onPreferenceChange(
                                Preference preference, Object newValue) {
                            applyAdaptiveControlledEnabled(
                                    Boolean.TRUE.equals(newValue));
                            return true;
                        }
                    });
        }
    }

    /* BUILD 9.76: Privacy settings belong to the
     * signed-in account (agent UUID from the activity
     * intent, the same identity search history uses).
     * Signed out, the page is disabled rather than
     * editing a shared/global copy. */
    private java.util.UUID privacyAccountId() {
        if (getActivity() == null) {
            return null;
        }
        java.util.UUID account = com.lumiyaviewer.lumiya
                .ui.common.ActivityUtils.getActiveAgentID(
                        getActivity().getIntent());
        return PrivacyAlarm.isValidAccount(account)
                ? account : null;
    }

    private boolean requirePrivacyAccount() {
        if (privacyAccountId() != null) {
            return true;
        }
        privacyToast("Sign in first, then use privacy "
                + "settings");
        return false;
    }

    /* BUILD 9.67: Privacy proximity alarm settings:
     * add by people search or from friends, tap a
     * listed avatar to remove them. The list itself
     * persists in PrivacyAlarm preferences, per
     * account since 9.76. */
    private void wirePrivacyAlarmPreferences() {
        final java.util.UUID account =
                privacyAccountId();
        /* Toggles: non-persistent checkboxes backed by
         * the account-scoped keys. The XML keys stay as
         * row ids only; nothing is written to the old
         * global keys, so one account's toggles cannot
         * carry over to another. */
        String[] toggles = {
                PrivacyAlarm.KEY_ENABLED,
                PrivacyAlarm.KEY_SOUND,
                PrivacyAlarm.KEY_HIGHER_ENABLED};
        for (final String key : toggles) {
            Preference pref = findPreference(key);
            if (pref instanceof androidx.preference
                    .CheckBoxPreference) {
                androidx.preference.CheckBoxPreference
                        check = (androidx.preference
                                .CheckBoxPreference) pref;
                check.setPersistent(false);
                check.setEnabled(account != null);
                check.setChecked(account == null
                        || PrivacyAlarm.isToggle(
                                getContext(), account,
                                key));
                check.setOnPreferenceChangeListener(
                        new Preference
                                .OnPreferenceChangeListener() {
                    @Override public boolean
                            onPreferenceChange(
                                    Preference p,
                                    Object newValue) {
                        java.util.UUID current =
                                privacyAccountId();
                        if (current == null
                                || !(newValue
                                        instanceof Boolean)) {
                            return false;
                        }
                        boolean value = ((Boolean)
                                newValue).booleanValue();
                        PrivacyAlarm.setToggle(
                                getContext(), current,
                                key, value);
                        if (PrivacyAlarm
                                .KEY_HIGHER_ENABLED
                                .equals(key)) {
                            /* On: hide listed friends
                             * now. Off: give their
                             * show-online back. */
                            new android.os.Handler(
                                    android.os.Looper
                                            .getMainLooper())
                                    .post(new Runnable() {
                                @Override public void
                                        run() {
                                    if (value) {
                                        enforceHigherRights();
                                    } else {
                                        restoreHigherRights();
                                    }
                                }
                            });
                        }
                        return true;
                    }
                });
            }
        }
        /* Signed out: the add/list/favorite rows are
         * disabled with the reason in their summary. */
        if (account == null) {
            String[] rows = {"privacy_alarm_add",
                    "privacy_alarm_list_pref",
                    "privacy_higher_add",
                    "privacy_higher_list_pref",
                    "privacy_higher_favorite_pref"};
            for (String row : rows) {
                Preference pref = findPreference(row);
                if (pref != null) {
                    pref.setEnabled(false);
                    pref.setSummary("Sign in first; "
                            + "privacy settings are "
                            + "per account");
                }
            }
        }
        Preference add = findPreference("privacy_alarm_add");
        if (add != null) {
            add.setOnPreferenceClickListener(
                    new Preference
                            .OnPreferenceClickListener() {
                @Override public boolean
                        onPreferenceClick(Preference p) {
                    showPrivacyAddChoices(false);
                    return true;
                }
            });
        }
        Preference list = findPreference(
                "privacy_alarm_list_pref");
        if (list != null) {
            list.setOnPreferenceClickListener(
                    new Preference
                            .OnPreferenceClickListener() {
                @Override public boolean
                        onPreferenceClick(Preference p) {
                    showPrivacyAlarmList(false);
                    return true;
                }
            });
        }
        updatePrivacyListSummary(false);
        /* BUILD 9.73: Privacy higher alert -- same
         * picker/list patterns, its own list, plus the
         * escape favorite-landmark picker. */
        Preference higherAdd = findPreference(
                "privacy_higher_add");
        if (higherAdd != null) {
            higherAdd.setOnPreferenceClickListener(
                    new Preference
                            .OnPreferenceClickListener() {
                @Override public boolean
                        onPreferenceClick(Preference p) {
                    showPrivacyAddChoices(true);
                    return true;
                }
            });
        }
        Preference higherList = findPreference(
                "privacy_higher_list_pref");
        if (higherList != null) {
            higherList.setOnPreferenceClickListener(
                    new Preference
                            .OnPreferenceClickListener() {
                @Override public boolean
                        onPreferenceClick(Preference p) {
                    showPrivacyAlarmList(true);
                    return true;
                }
            });
        }
        Preference favorite = findPreference(
                "privacy_higher_favorite_pref");
        if (favorite != null) {
            favorite.setOnPreferenceClickListener(
                    new Preference
                            .OnPreferenceClickListener() {
                @Override public boolean
                        onPreferenceClick(Preference p) {
                    showHigherFavoritePicker(false);
                    return true;
                }
            });
        }
        updatePrivacyListSummary(true);
        updateHigherFavoriteSummary();
    }

    /* Turn show-online off for higher-listed friends
     * right away (also enforced on login). */
    private void enforceHigherRights() {
        if (getContext() == null
                || getActivity() == null) {
            return;
        }
        com.lumiyaviewer.lumiya.slproto.users.manager
                .UserManager userManager =
                com.lumiyaviewer.lumiya.ui.common
                        .ActivityUtils.getUserManager(
                                getActivity().getIntent());
        if (userManager == null
                || userManager.getActiveAgentCircuit()
                        == null) {
            return;
        }
        PrivacyAlarm.enforceHigherAlertRights(
                userManager.getActiveAgentCircuit(),
                userManager);
    }

    /* BUILD 9.76: higher-alert master toggle off --
     * listed friends get show-online back. */
    private void restoreHigherRights() {
        if (getContext() == null
                || getActivity() == null) {
            return;
        }
        com.lumiyaviewer.lumiya.slproto.users.manager
                .UserManager userManager =
                com.lumiyaviewer.lumiya.ui.common
                        .ActivityUtils.getUserManager(
                                getActivity().getIntent());
        if (userManager == null
                || userManager.getActiveAgentCircuit()
                        == null) {
            return;
        }
        PrivacyAlarm.restoreAllHigherOnline(
                userManager.getActiveAgentCircuit(),
                userManager);
    }

    private void updateHigherFavoriteSummary() {
        Preference favorite = findPreference(
                "privacy_higher_favorite_pref");
        if (favorite == null || getContext() == null) {
            return;
        }
        java.util.UUID account = privacyAccountId();
        if (account == null) {
            return;
        }
        PrivacyAlarm.Entry selected =
                PrivacyAlarm.loadFavorite(getContext(),
                        account);
        favorite.setSummary(selected == null
                ? "No favorite landmark selected; "
                        + "tap to choose"
                : selected.name
                        + " (tap to change)");
    }

    /* Favorite-landmark picker: landmarks in the
     * inventory Favorites folder, links resolved.
     * Loaded off the UI thread; one delayed retry if
     * the folder had not been fetched yet. */
    private void showHigherFavoritePicker(
            final boolean isRetry) {
        if (getContext() == null
                || getActivity() == null) {
            return;
        }
        final com.lumiyaviewer.lumiya.slproto.users.manager
                .UserManager userManager =
                com.lumiyaviewer.lumiya.ui.common
                        .ActivityUtils.getUserManager(
                                getActivity().getIntent());
        if (userManager == null
                || userManager.getActiveAgentCircuit()
                        == null) {
            privacyToast("Sign in first, then choose "
                    + "a favorite landmark");
            return;
        }
        if (!isRetry) {
            privacyToast("Loading favorite landmarks...");
        }
        Runnable load = new Runnable() {
            @Override public void run() {
                final java.util.List<PrivacyAlarm.Entry>
                        landmarks = PrivacyAlarm
                                .loadFavoriteLandmarks(
                                        userManager);
                android.os.Handler main =
                        new android.os.Handler(
                                android.os.Looper
                                        .getMainLooper());
                main.post(new Runnable() {
                    @Override public void run() {
                        showHigherFavoritePickerLoaded(
                                landmarks, isRetry);
                    }
                });
            }
        };
        java.util.concurrent.Executor executor =
                userManager.getDatabaseExecutor();
        if (executor != null) {
            executor.execute(load);
        } else {
            load.run();
        }
    }

    private void showHigherFavoritePickerLoaded(
            final java.util.List<PrivacyAlarm.Entry>
                    landmarks, boolean isRetry) {
        if (getContext() == null || !isAdded()) {
            return;
        }
        if (landmarks == null || landmarks.isEmpty()) {
            if (!isRetry) {
                new android.os.Handler(
                        android.os.Looper.getMainLooper())
                        .postDelayed(new Runnable() {
                    @Override public void run() {
                        showHigherFavoritePicker(true);
                    }
                }, 3000L);
                privacyToast("Loading favorites from "
                        + "inventory...");
            } else {
                privacyToast("No favorite landmarks "
                        + "found; add a landmark to "
                        + "your Favorites folder first");
            }
            return;
        }
        final PrivacyAlarm.Entry selected =
                PrivacyAlarm.loadFavorite(getContext(),
                        privacyAccountId());
        final boolean hasSelected = selected != null;
        CharSequence[] names = new CharSequence[
                landmarks.size()
                        + (hasSelected ? 1 : 0)];
        for (int i = 0; i < landmarks.size(); i++) {
            names[i] = landmarks.get(i).name;
        }
        if (hasSelected) {
            names[landmarks.size()] =
                    "Clear selected favorite";
        }
        new AlertDialog.Builder(getContext())
                .setTitle("Escape favorite landmark")
                .setItems(names,
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        if (which >= landmarks.size()) {
                            PrivacyAlarm.clearFavorite(
                                    getContext(),
                                    privacyAccountId());
                            privacyToast("Favorite "
                                    + "landmark cleared");
                        } else {
                            PrivacyAlarm.Entry entry =
                                    landmarks.get(which);
                            PrivacyAlarm.saveFavorite(
                                    getContext(),
                                    privacyAccountId(),
                                    entry.id, entry.name);
                            privacyToast(entry.name
                                    + " selected as the "
                                    + "escape favorite");
                        }
                        updateHigherFavoriteSummary();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updatePrivacyListSummary(
            boolean higher) {
        Preference list = findPreference(higher
                ? "privacy_higher_list_pref"
                : "privacy_alarm_list_pref");
        if (list == null || getContext() == null) {
            return;
        }
        java.util.UUID account = privacyAccountId();
        if (account == null) {
            return;
        }
        int count = (higher
                ? PrivacyAlarm.loadHigherList(
                        getContext(), account)
                : PrivacyAlarm.loadList(getContext(),
                        account))
                .size();
        list.setSummary(count == 0
                ? "No avatars listed yet"
                : count + (count == 1
                        ? " avatar listed; tap to remove"
                        : " avatars listed; tap to remove"));
    }

    private void privacyToast(String message) {
        if (canShowDialog996()) {
            android.widget.Toast.makeText(getContext(),
                    message,
                    android.widget.Toast.LENGTH_SHORT)
                    .show();
        }
    }

    private void addPrivacyEntry(java.util.UUID id,
            String name, boolean higher) {
        if (getContext() == null
                || !requirePrivacyAccount()) {
            return;
        }
        java.util.UUID account = privacyAccountId();
        boolean added = higher
                ? PrivacyAlarm.addToHigherList(
                        getContext(), account, id, name)
                : PrivacyAlarm.addToList(getContext(),
                        account, id, name);
        if (added) {
            privacyToast(name + " added to the "
                    + (higher ? "higher alert list"
                            : "privacy alarm list"));
            if (higher) {
                /* Friend? Show-online off right away. */
                enforceHigherRights();
            }
        } else {
            privacyToast(name + " is already listed");
        }
        updatePrivacyListSummary(higher);
    }

    private void showPrivacyAddChoices(
            final boolean higher) {
        if (getContext() == null
                || !requirePrivacyAccount()) {
            return;
        }
        new AlertDialog.Builder(getContext())
                .setTitle("Add avatar")
                .setItems(new CharSequence[] {
                        "Search by name",
                        "Add from friends"},
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        if (which == 0) {
                            showPrivacyNameSearch(higher);
                        } else {
                            showPrivacyFriendPicker(higher);
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPrivacyNameSearch(
            final boolean higher) {
        if (getContext() == null
                || getActivity() == null) {
            return;
        }
        final android.widget.EditText input =
                new android.widget.EditText(getContext());
        input.setHint("Avatar name");
        input.setSingleLine(true);
        new AlertDialog.Builder(getContext())
                .setTitle("Search by name")
                .setView(input)
                .setPositiveButton("Search",
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        String text = input.getText()
                                .toString().trim();
                        if (text.isEmpty()
                                || getActivity() == null) {
                            return;
                        }
                        privacyToast("Searching...");
                        boolean sent = PrivacyAlarm
                                .searchPeople(
                                        getActivity(), text,
                                new PrivacyAlarm
                                        .PeopleSearchCallback() {
                            @Override public void onResults(
                                    java.util.List<
                                            PrivacyAlarm
                                                    .Entry>
                                            results) {
                                showPrivacySearchResults(
                                        results, higher);
                            }
                        });
                        if (!sent) {
                            privacyToast("Sign in first, "
                                    + "then search");
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPrivacySearchResults(
            final java.util.List<PrivacyAlarm.Entry>
                    results, final boolean higher) {
        if (getContext() == null) {
            return;
        }
        if (results == null || results.isEmpty()) {
            privacyToast("No avatars found");
            return;
        }
        CharSequence[] names =
                new CharSequence[results.size()];
        for (int i = 0; i < results.size(); i++) {
            names[i] = results.get(i).name;
        }
        new AlertDialog.Builder(getContext())
                .setTitle("Add avatar")
                .setItems(names,
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        PrivacyAlarm.Entry entry =
                                results.get(which);
                        addPrivacyEntry(entry.id,
                                entry.name, higher);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /* BUILD 9.68: load the picker from FriendDao +
     * UserNameDao (PrivacyAlarm.loadFriendEntries) off
     * the UI thread. The 9.67 version read a brand-new
     * FriendDisplayDataList synchronously; that list is
     * empty until requestRefresh + name subscriptions
     * populate it, so the picker always said "not
     * loaded yet". Friends with no cached name are
     * subscribed to the user-names pool (which triggers
     * resolution) and their row fills in live;
     * subscriptions are dropped when the dialog goes. */
    private void showPrivacyFriendPicker(
            final boolean higher) {
        if (getContext() == null
                || getActivity() == null
                || privacyFriendPickerActive) {
            return;
        }
        final com.lumiyaviewer.lumiya.slproto.users.manager
                .UserManager userManager =
                com.lumiyaviewer.lumiya.ui.common
                        .ActivityUtils.getUserManager(
                                getActivity().getIntent());
        if (userManager == null) {
            privacyToast("Sign in first, then add "
                    + "from friends");
            return;
        }
        privacyFriendPickerActive = true;
        privacyToast("Loading friends...");
        Runnable load = new Runnable() {
            @Override public void run() {
                final java.util.List<PrivacyAlarm.Entry>
                        friends = PrivacyAlarm
                                .loadFriendEntries(
                                        userManager);
                android.os.Handler main =
                        new android.os.Handler(
                                android.os.Looper
                                        .getMainLooper());
                main.post(new Runnable() {
                    @Override public void run() {
                        showPrivacyFriendPickerLoaded(
                                userManager, friends,
                                higher);
                    }
                });
            }
        };
        java.util.concurrent.Executor executor =
                userManager.getDatabaseExecutor();
        if (executor != null) {
            executor.execute(load);
        } else {
            load.run();
        }
    }

    /* Alarm-list entry point (9.68 seam). */
    private void showPrivacyFriendPickerLoaded(
            com.lumiyaviewer.lumiya.slproto.users
                    .manager.UserManager userManager,
            java.util.List<PrivacyAlarm.Entry> friends) {
        showPrivacyFriendPickerLoaded(userManager,
                friends, false);
    }

    private void showPrivacyFriendPickerLoaded(
            final com.lumiyaviewer.lumiya.slproto.users
                    .manager.UserManager userManager,
            final java.util.List<PrivacyAlarm.Entry>
                    friends, final boolean higher) {
        if (getContext() == null || getActivity() == null
                || !isAdded()) {
            privacyFriendPickerActive = false;
            return;
        }
        if (friends == null || friends.isEmpty()) {
            privacyFriendPickerActive = false;
            privacyToast("No friends found on this "
                    + "account; try search by name");
            return;
        }
        final java.util.List<String> labels =
                new java.util.ArrayList<String>();
        for (PrivacyAlarm.Entry entry : friends) {
            labels.add(privacyFriendLabel(entry));
        }
        final ArrayAdapter<String> adapter =
                new ArrayAdapter<String>(getContext(),
                        android.R.layout
                                .simple_list_item_1,
                        labels);
        final java.util.List<com.lumiyaviewer.lumiya
                .react.Subscription<java.util.UUID,
                        com.lumiyaviewer.lumiya.dao
                                .UserName>> nameSubs =
                new java.util.ArrayList<com.lumiyaviewer
                        .lumiya.react.Subscription<
                                java.util.UUID,
                                com.lumiyaviewer.lumiya
                                        .dao.UserName>>();
        AlertDialog dialog = new AlertDialog.Builder(
                getContext())
                .setTitle("Add from friends")
                .setAdapter(adapter,
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        PrivacyAlarm.Entry entry =
                                friends.get(which);
                        if (entry.name == null
                                || entry.name.trim()
                                        .isEmpty()) {
                            privacyToast("That name is "
                                    + "still loading; "
                                    + "try again in a "
                                    + "moment");
                            return;
                        }
                        addPrivacyEntry(entry.id,
                                entry.name, higher);
                    }
                })
                .setNegativeButton("Cancel", null)
                .create();
        dialog.setOnDismissListener(
                new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(
                    DialogInterface d) {
                privacyFriendPickerActive = false;
                for (com.lumiyaviewer.lumiya.react
                        .Subscription<java.util.UUID,
                                com.lumiyaviewer.lumiya
                                        .dao.UserName> sub
                        : nameSubs) {
                    sub.unsubscribe();
                }
                nameSubs.clear();
            }
        });
        dialog.show();
        /* Resolve any names that were not cached. */
        for (int i = 0; i < friends.size(); i++) {
            final int index = i;
            PrivacyAlarm.Entry entry = friends.get(i);
            if (entry.name != null
                    && !entry.name.trim().isEmpty()) {
                continue;
            }
            nameSubs.add(userManager.getUserNames()
                    .subscribe(entry.id,
                            new com.lumiyaviewer.lumiya
                                    .react
                                    .UIThreadExecutor(),
                            new com.lumiyaviewer.lumiya
                                    .react.Subscription
                                    .OnData<com.lumiyaviewer
                                            .lumiya.dao
                                            .UserName>() {
                @Override public void onData(
                        com.lumiyaviewer.lumiya.dao
                                .UserName userName) {
                    String name = PrivacyAlarm
                            .friendDisplayName(userName);
                    if (name.isEmpty()
                            || index >= friends.size()) {
                        return;
                    }
                    PrivacyAlarm.Entry old =
                            friends.get(index);
                    PrivacyAlarm.Entry updated =
                            new PrivacyAlarm.Entry(
                                    old.id, name,
                                    old.online);
                    friends.set(index, updated);
                    labels.set(index,
                            privacyFriendLabel(updated));
                    adapter.notifyDataSetChanged();
                }
            }));
        }
    }

    private String privacyFriendLabel(
            PrivacyAlarm.Entry entry) {
        String name = entry.name == null
                || entry.name.trim().isEmpty()
                ? "Loading name..." : entry.name;
        return entry.online ? name + " (online)" : name;
    }

    private void showPrivacyAlarmList(
            final boolean higher) {
        if (getContext() == null
                || !requirePrivacyAccount()) {
            return;
        }
        final java.util.UUID account =
                privacyAccountId();
        final java.util.List<PrivacyAlarm.Entry> entries =
                higher ? PrivacyAlarm.loadHigherList(
                                getContext(), account)
                        : PrivacyAlarm.loadList(
                                getContext(), account);
        if (entries.isEmpty()) {
            privacyToast("No avatars listed yet");
            return;
        }
        CharSequence[] names =
                new CharSequence[entries.size()];
        for (int i = 0; i < entries.size(); i++) {
            names[i] = entries.get(i).name;
        }
        new AlertDialog.Builder(getContext())
                .setTitle(higher
                        ? "Higher alert list - tap "
                                + "to remove"
                        : "Alarm list - tap to remove")
                .setItems(names,
                        new DialogInterface
                                .OnClickListener() {
                    @Override public void onClick(
                            DialogInterface d, int which) {
                        final PrivacyAlarm.Entry entry =
                                entries.get(which);
                        new AlertDialog.Builder(
                                getContext())
                                .setMessage("Remove "
                                        + entry.name
                                        + " from the "
                                        + (higher
                                                ? "higher "
                                                        + "alert "
                                                : "privacy "
                                                        + "alarm ")
                                        + "list?"
                                        + (higher
                                                ? " If they "
                                                        + "are your "
                                                        + "friend, "
                                                        + "their "
                                                        + "show-online "
                                                        + "will be "
                                                        + "turned "
                                                        + "back on."
                                                : ""))
                                .setPositiveButton("Remove",
                                        new DialogInterface
                                                .OnClickListener() {
                                    public void
                                            onClick(
                                            DialogInterface d2,
                                            int w2) {
                                        if (higher) {
                                            com.lumiyaviewer
                                                    .lumiya
                                                    .slproto
                                                    .users
                                                    .manager
                                                    .UserManager um =
                                                    currentUserManager();
                                            int result =
                                                    PrivacyAlarm
                                                    .removeFromHigherListAndRestore(
                                                            getContext(),
                                                            account,
                                                            entry.id,
                                                            um == null
                                                                    ? null
                                                                    : um.getActiveAgentCircuit(),
                                                            um);
                                            if (result == 2) {
                                                privacyToast(
                                                        entry.name
                                                        + " removed; "
                                                        + "show-online "
                                                        + "restored");
                                            } else if (result
                                                    == 1) {
                                                privacyToast(
                                                        entry.name
                                                        + " removed");
                                            }
                                        } else {
                                            PrivacyAlarm
                                                    .removeFromList(
                                                            getContext(),
                                                            account,
                                                            entry.id);
                                        }
                                        updatePrivacyListSummary(
                                                higher);
                                    }
                                })
                                .setNegativeButton(
                                        "Cancel", null)
                                .show();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDetach() {
        super.onDetach();
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).onFragmentTitleUpdated();
        }
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.preference.PreferenceManager.OnPreferenceTreeClickListener
    public boolean onPreferenceTreeClick(Preference preference) {
        NotificationChannels.Channel channelByType;
        Intrinsics.checkNotNullParameter(preference, "preference");
        if (preference instanceof PreferenceSubPage) {
            NotificationType notificationType = ((PreferenceSubPage) preference).getNotificationType();
            if (notificationType != null && (channelByType = NotificationChannels.INSTANCE.getInstance().getChannelByType(notificationType)) != null) {
                NotificationChannels companion = NotificationChannels.INSTANCE.getInstance();
                Context contextRequireContext = requireContext();
                Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
                if (companion.showSystemNotificationSettings(contextRequireContext, this, channelByType)) {
                    return true;
                }
            }
            DetailsActivity.Companion companion2 = DetailsActivity.INSTANCE;
            FragmentActivity fragmentActivityRequireActivity = requireActivity();
            Intrinsics.checkNotNullExpressionValue(fragmentActivityRequireActivity, "requireActivity(...)");
            companion2.showEmbeddedDetails(fragmentActivityRequireActivity, SettingsSubPageFragment.class, INSTANCE.makeSelection(((PreferenceSubPage) preference).getPageResource()));
            return true;
        }
        if (preference instanceof RingtonePreference) {
            handleRingtonePreference((RingtonePreference) preference);
            return true;
        }
        if (preference instanceof CacheLocationPreference) {
            handleCacheLocationPreference((CacheLocationPreference) preference);
            return true;
        }
        if (!(preference instanceof ClearCachePreference)) {
            return super.onPreferenceTreeClick(preference);
        }
        handleClearCachePreference(preference.getKey());
        return true;
    }

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onStart() {
        super.onStart();
        FragmentActivity activity = getActivity();
        if (activity instanceof DetailsActivity) {
            ((DetailsActivity) activity).onFragmentTitleUpdated();
        }
    }

    /* JADX INFO: compiled from: SettingsFragment.kt */
    @Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\bH\u0007R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/SettingsFragment$Companion;", "", "()V", "PREF_RESOURCE_KEY", "", "makeSelection", "Landroid/os/Bundle;", "i", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final Bundle makeSelection(int i) {
            Bundle bundle = new Bundle();
            bundle.putInt(SettingsFragment.PREF_RESOURCE_KEY, i);
            return bundle;
        }
    }
}
