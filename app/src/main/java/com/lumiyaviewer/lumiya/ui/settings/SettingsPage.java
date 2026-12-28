package com.lumiyaviewer.lumiya.ui.settings;

import com.lumiyaviewer.lumiya.phoenix.R;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: SettingsPage.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\r\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0017\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0002\u0010\u0005J\u0006\u0010\u0006\u001a\u00020\u0003J\u0006\u0010\u0007\u001a\u00020\u0003R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000f¨\u0006\u0010"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/SettingsPage;", "", "pageResourceId", "", "pageTitle", "(Ljava/lang/String;III)V", "getPageResourceId", "getPageTitle", "PageConnection", "PageAppearance", "PageChat", "PageSound", "PageNotifications", "Page3D", "PageRLV", "PageCache", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum SettingsPage {
    PageConnection(R.xml.preferences_connection, R.string.prefs_category_connection),
    PageAppearance(R.xml.preferences_appearance, R.string.prefs_category_appearance),
    PageChat(R.xml.preferences_chat, R.string.prefs_category_chat),
    PageSound(R.xml.preferences_sound, R.string.prefs9171_sound_media),
    PageNotifications(R.xml.preferences_notifications, R.string.prefs_category_notifications),
    /* BUILD 9.67: Privacy proximity alarm. */
    PagePrivacy(R.xml.preferences_privacy, R.string.prefs_category_privacy),
    /* BUILD 9.171: settings tidy-up titles
     * (Graphics and performance / Sound and
     * media / Storage and cache). */
    Page3D(R.xml.preferences_3d, R.string.prefs9171_graphics),
    PageRLV(R.xml.preferences_rlv, R.string.prefs_category_rlv),
    PageCache(R.xml.preferences_cache, R.string.prefs9171_storage_cache);

    private final int pageResourceId;
    private final int pageTitle;
    private static final /* synthetic */ SettingsPage[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<SettingsPage> getEntries() {
        return $ENTRIES;
    }

    SettingsPage(int pageResourceId, int pageTitle) {
        this.pageResourceId = pageResourceId;
        this.pageTitle = pageTitle;
    }

    public final int getPageResourceId() {
        return this.pageResourceId;
    }

    public final int getPageTitle() {
        return this.pageTitle;
    }
}
