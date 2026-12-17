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
            ImmutableList<File> immutableList = this.cacheDirs;
            if (immutableList != null) {
                UnmodifiableIterator<File> it = immutableList.iterator();
                while (it.hasNext()) {
                    File dir = it.next();
                    Intrinsics.checkNotNull(dir);
                    FileUtils.clearFolder(dir);
                }
                return null;
            }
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
                progressDialog.dismiss();
            }
            if (GlobalOptions.INSTANCE.getInstance().isCacheDirUsed()) {
                SettingsFragment.this.askForRestart();
            }
        }

        @Override // android.os.AsyncTask
        protected void onPreExecute() {
            this.cacheDirs = GlobalOptions.INSTANCE.getInstance().getAvailableCacheDirs();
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

    private final void handleClearCachePreference() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage(R.string.clear_cache_dialog_message);
        builder.setCancelable(true);
        builder.setNegativeButton("No", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.settings.SettingsFragment$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                dialogInterface.cancel();
            }
        });
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() { // from class: com.lumiyaviewer.lumiya.ui.settings.SettingsFragment$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsFragment.handleClearCachePreference$lambda$4(SettingsFragment.this, dialogInterface, i);
            }
        });
        builder.create().show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void handleClearCachePreference$lambda$4(SettingsFragment this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        dialogInterface.dismiss();
        this$0.new ClearCacheTask().execute(new Void[0]);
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
            getPreferenceScreen().addPreference(fade);
        }
        Preference soundOnNotify = findPreference("soundOnNotify");
        if (soundOnNotify != null) {
            soundOnNotify.setVisible(!NotificationChannels.INSTANCE.getInstance().areNotificationsSystemControlled());
        }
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
        handleClearCachePreference();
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
