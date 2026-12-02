package com.lumiyaviewer.lumiya.ui.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import androidx.core.view.ViewCompat;
import com.google.common.base.Objects;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.phoenix.R;
import com.lumiyaviewer.lumiya.ui.media.NotificationSounds;
import com.lumiyaviewer.lumiya.utils.LEDAction;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: NotificationSettings.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0007\b\u0016\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J\b\u0010\u0011\u001a\u00020\u0006H\u0016J\b\u0010\u0012\u001a\u00020\u0013H\u0016J\u0010\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u0015\u001a\u00020\bH\u0002J(\u0010\u0016\u001a\u00020\b2\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0015\u001a\u00020\b2\u0006\u0010\u0019\u001a\u00020\u00132\u0006\u0010\u001a\u001a\u00020\u0013H\u0002J\n\u0010\u001b\u001a\u0004\u0018\u00010\bH\u0016J\u0015\u0010\u001c\u001a\u00020\b2\u0006\u0010\u0017\u001a\u00020\u0018H\u0000¢\u0006\u0002\b\u001dJ\b\u0010\u001e\u001a\u00020\nH\u0016R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/NotificationSettings;", "", "type", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "(Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;)V", "blinkAction", "Lcom/lumiyaviewer/lumiya/utils/LEDAction;", "blinkColor", "", "notificationEnabled", "", "ringtone", "soundEnabled", "Load", "", "sharedPreferences", "Landroid/content/SharedPreferences;", "getLEDAction", "getLEDColor", "", "getPrefColor", "str", "getPreferenceValueName", "context", "Landroid/content/Context;", "i", "i2", "getRingtone", "getSummary", "getSummary$app_debug", "isEnabled", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class NotificationSettings {
    private LEDAction blinkAction;
    private String blinkColor;
    private boolean notificationEnabled;
    private String ringtone;
    private boolean soundEnabled;
    private final NotificationType type;

    public NotificationSettings(NotificationType type) {
        Intrinsics.checkNotNullParameter(type, "type");
        this.type = type;
        this.ringtone = "";
        this.blinkAction = LEDAction.None;
        this.blinkColor = "red";
    }

    private final int getPrefColor(String str) {
        if (str.length() != 6) {
            return 0;
        }
        try {
            return Integer.parseInt(str, 16) | ViewCompat.MEASURED_STATE_MASK;
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return 0;
        }
    }

    private final String getPreferenceValueName(Context context, String str, int i, int i2) {
        String[] stringArray = context.getResources().getStringArray(i);
        Intrinsics.checkNotNullExpressionValue(stringArray, "getStringArray(...)");
        String[] stringArray2 = context.getResources().getStringArray(i2);
        Intrinsics.checkNotNullExpressionValue(stringArray2, "getStringArray(...)");
        int length = stringArray.length;
        for (int j = 0; j < length; j++) {
            if (Intrinsics.areEqual(stringArray[j], str)) {
                String str2 = stringArray2[j];
                Intrinsics.checkNotNullExpressionValue(str2, "get(...)");
                return str2;
            }
        }
        return "";
    }

    public void Load(SharedPreferences sharedPreferences) {
        Uri uri;
        Intrinsics.checkNotNullParameter(sharedPreferences, "sharedPreferences");
        this.notificationEnabled = sharedPreferences.getBoolean(this.type.getEnableKey(), true);
        this.soundEnabled = sharedPreferences.getBoolean(this.type.getPlaySoundKey(), true);
        NotificationSounds notificationSounds = NotificationSounds.defaultSounds.get(this.type);
        this.ringtone = sharedPreferences.getString(this.type.getRingtoneKey(), (notificationSounds == null || (uri = notificationSounds.getUri()) == null) ? null : uri.toString());
        this.blinkAction = LEDAction.INSTANCE.getByPreferenceString(sharedPreferences.getString(this.type.getBlinkKey(), "none"));
        String string = sharedPreferences.getString(this.type.getBlinkColorKey(), "FF0000");
        this.blinkColor = string != null ? string : "FF0000";
    }

    /* JADX INFO: renamed from: getLEDAction, reason: from getter */
    public LEDAction getBlinkAction() {
        return this.blinkAction;
    }

    public int getLEDColor() {
        return getPrefColor(this.blinkColor);
    }

    public String getRingtone() {
        if (this.soundEnabled) {
            return this.ringtone;
        }
        return null;
    }

    public final String getSummary$app_debug(Context context) {
        String str;
        String string;
        String title;
        Intrinsics.checkNotNullParameter(context, "context");
        if (this.ringtone != null) {
            Uri parse = Uri.parse(this.ringtone);
            NotificationSounds notificationSounds = NotificationSounds.defaultSounds.get(this.type);
            if (Objects.equal(notificationSounds != null ? notificationSounds.getUri() : null, parse)) {
                title = "Default";
            } else {
                String str2 = this.ringtone;
                Intrinsics.checkNotNull(str2);
                if (str2.length() == 0) {
                    title = "Silent";
                } else {
                    Ringtone ringtone = RingtoneManager.getRingtone(context, parse);
                    title = ringtone != null ? ringtone.getTitle(context) : null;
                    if (title == null) {
                        title = "No sound selected";
                    }
                }
            }
            str = title;
        } else {
            str = "Default";
        }
        String preferenceValueName = getPreferenceValueName(context, this.blinkColor, R.array.pref_led_color_values, R.array.pref_led_color);
        if (!this.notificationEnabled) {
            return "Do nothing";
        }
        String str3 = this.soundEnabled ? "Notify, play sound (" + str + ')' : "Notify";
        if (LEDAction.None != this.blinkAction) {
            StringBuilder sbAppend = new StringBuilder().append(str3).append(", blink ");
            if (Strings.isNullOrEmpty(preferenceValueName)) {
                string = "";
            } else {
                StringBuilder sb = new StringBuilder();
                String lowerCase = preferenceValueName.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                string = sb.append(lowerCase).append(' ').toString();
            }
            return sbAppend.append(string).append("LED").toString();
        }
        return str3;
    }

    /* JADX INFO: renamed from: isEnabled, reason: from getter */
    public boolean getNotificationEnabled() {
        return this.notificationEnabled;
    }
}
