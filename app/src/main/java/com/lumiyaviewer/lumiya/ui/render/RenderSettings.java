package com.lumiyaviewer.lumiya.ui.render;

import android.content.SharedPreferences;
import com.google.vr.cardboard.VrSettingsProviderContract;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: RenderSettings.kt */
/* JADX INFO: loaded from: classes16.dex */
@Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\u0018\u0000 \b2\u00020\u0001:\u0001\bB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0010\u0010\u0005\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\u00068\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/RenderSettings;", "", "sharedPreferences", "Landroid/content/SharedPreferences;", "(Landroid/content/SharedPreferences;)V", "avatarCountLimit", "", "drawDistance", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class RenderSettings {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    public final int avatarCountLimit;
    public final int drawDistance;

    @JvmStatic
    public static final int parseIntSetting(String str, int i) {
        return INSTANCE.parseIntSetting(str, i);
    }

    public RenderSettings(SharedPreferences sharedPreferences) {
        Intrinsics.checkNotNullParameter(sharedPreferences, "sharedPreferences");
        this.drawDistance = INSTANCE.parseIntSetting(sharedPreferences.getString("drawDistance", "20"), 20);
        this.avatarCountLimit = INSTANCE.parseIntSetting(sharedPreferences.getString("avatarCountLimit", "5"), 5);
    }

    /* JADX INFO: compiled from: RenderSettings.kt */
    @Metadata(d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u00062\u0006\u0010\u0007\u001a\u00020\u0004H\u0007¨\u0006\b"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/render/RenderSettings$Companion;", "", "()V", "parseIntSetting", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "default", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final int parseIntSetting(String value, int i) {
            Integer intOrNull;
            return (value == null || (intOrNull = StringsKt.toIntOrNull(value)) == null) ? i : intOrNull.intValue();
        }
    }
}
