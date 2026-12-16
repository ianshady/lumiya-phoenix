package com.lumiyaviewer.lumiya.ui.common;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.widget.Toolbar;
import androidx.appcompat.app.AppCompatActivity;
import com.lumiyaviewer.lumiya.Debug;
import com.lumiyaviewer.lumiya.GlobalOptions;
import com.lumiyaviewer.lumiya.eventbus.EventBus;
import com.lumiyaviewer.lumiya.eventbus.EventHandler;
import com.lumiyaviewer.lumiya.ui.ThemeMapper;
import com.lumiyaviewer.lumiya.ui.settings.ThemeChangedEvent;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: ThemedActivity.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\u0012\u0010\b\u001a\u00020\t2\b\u0010\n\u001a\u0004\u0018\u00010\u000bH\u0014J\b\u0010\f\u001a\u00020\tH\u0014J\b\u0010\r\u001a\u00020\tH\u0014J\b\u0010\u000e\u001a\u00020\tH\u0014J\u0010\u0010\u000f\u001a\u00020\t2\u0006\u0010\u0010\u001a\u00020\u0011H\u0017R\u0014\u0010\u0003\u001a\u00020\u00048DX\u0084\u0004¢\u0006\u0006\u001a\u0004\b\u0003\u0010\u0005R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/common/ThemedActivity;", "Landroidx/appcompat/app/AppCompatActivity;", "()V", "isLightTheme", "", "()Z", "selectedThemeId", "", "onCreate", "", "savedInstanceState", "Landroid/os/Bundle;", "onResume", "onStart", "onStop", "onThemeChangedEvent", "themeChangedEvent", "Lcom/lumiyaviewer/lumiya/ui/settings/ThemeChangedEvent;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class ThemedActivity extends AppCompatActivity {
    private int selectedThemeId = -1;

    protected final boolean isLightTheme() {
        /* BUILD 9.48: explicit light-family check. The old
         * "anything that is not the blue theme is light"
         * test would have misread every new dark theme
         * (grey/warm/teal) as light. */
        return this.selectedThemeId == com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_LightSoft
                || this.selectedThemeId == com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_PinkSoft
                || this.selectedThemeId == com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Light
                || this.selectedThemeId == com.lumiyaviewer.lumiya.R.style.Theme_Lumiya_Pink;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        this.selectedThemeId = GlobalOptions.INSTANCE.getInstance().themeResourceId;
        Debug.Printf("Theme: activity theme 0x%x", Integer.valueOf(this.selectedThemeId));
        setTheme(this instanceof ThemeMapper ? ((ThemeMapper) this).mapThemeResourceId(this.selectedThemeId) : this.selectedThemeId);
        super.onCreate(savedInstanceState);
        postCompactTopBar();
    }

    /* BUILD 9.41 (Nessa 2026-12-14): the 75% compact top bar
     * applies across the whole app, not just the world view.
     * Posted on the decor view so the AppCompat action bar
     * exists by the time it runs; NoActionBar/dialog themes
     * have no action_bar and are a no-op. WorldView's own
     * toolbar carries a different id (R.id.toolbar), so it is
     * never double-shrunk here. Idempotent: the height is
     * recomputed from the theme actionBarSize every time,
     * never derived from the bar's current height, so calling
     * from both onCreate and onResume cannot compound. */
    private void postCompactTopBar() {
        if (getWindow() == null) {
            return;
        }
        final View decor = getWindow().getDecorView();
        if (decor == null) {
            return;
        }
        decor.post(new Runnable() {
            @Override
            public void run() {
                View bar = decor.findViewById(
                        androidx.appcompat.R.id.action_bar);
                if (bar instanceof Toolbar) {
                    CompactTopBar.apply(ThemedActivity.this,
                            (Toolbar) bar);
                }
            }
        });
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        int themeResourceId = GlobalOptions.INSTANCE.getInstance().themeResourceId;
        Debug.Printf("Theme: resume, new activity theme 0x%x", Integer.valueOf(themeResourceId));
        if (this.selectedThemeId == themeResourceId || this.selectedThemeId == -1) {
            postCompactTopBar();
            return;
        }
        onThemeChangedEvent(new ThemeChangedEvent(themeResourceId));
        postCompactTopBar();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
        EventBus.INSTANCE.getInstance().subscribe((Activity) this);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        EventBus.INSTANCE.getInstance().unsubscribeActivity(this);
        super.onStop();
    }

    @EventHandler
    public void onThemeChangedEvent(ThemeChangedEvent themeChangedEvent) {
        Intrinsics.checkNotNullParameter(themeChangedEvent, "themeChangedEvent");
        Debug.Printf("Theme: old theme id 0x%x, new theme id 0x%x", Integer.valueOf(this.selectedThemeId), Integer.valueOf(themeChangedEvent.themeResourceId));
        recreate();
    }
}
