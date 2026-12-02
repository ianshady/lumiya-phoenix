package com.lumiyaviewer.lumiya.ui.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.TypedArray;
import android.util.AttributeSet;
import androidx.preference.Preference;
import com.lumiyaviewer.lumiya.R;
import com.lumiyaviewer.lumiya.ui.notify.NotificationChannels;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PreferenceSubPage.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\r\n\u0000\b\u0016\u0018\u00002\u00020\u0001B\u000f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004B\u0017\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006¢\u0006\u0002\u0010\u0007B\u001f\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\t¢\u0006\u0002\u0010\nB'\b\u0016\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\u000b\u001a\u00020\t¢\u0006\u0002\u0010\fJ(\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tH\u0002J\b\u0010\u0014\u001a\u0004\u0018\u00010\u000eJ\u0006\u0010\u0015\u001a\u00020\tJ\n\u0010\u0016\u001a\u0004\u0018\u00010\u0017H\u0016R\u0010\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/PreferenceSubPage;", "Landroidx/preference/Preference;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "attributeSet", "Landroid/util/AttributeSet;", "(Landroid/content/Context;Landroid/util/AttributeSet;)V", "i", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "i2", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "notificationType", "Lcom/lumiyaviewer/lumiya/ui/settings/NotificationType;", "pageNotificationDetails", "", "pageResource", "applyAttributes", "", "getNotificationType", "getPageResource", "getSummary", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public class PreferenceSubPage extends Preference {
    private NotificationType notificationType;
    private boolean pageNotificationDetails;
    private int pageResource;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PreferenceSubPage(Context context) {
        super(context);
        Intrinsics.checkNotNullParameter(context, "context");
        this.pageResource = 0;
        this.pageNotificationDetails = false;
        this.notificationType = null;
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PreferenceSubPage(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(attributeSet, "attributeSet");
        this.pageResource = 0;
        this.pageNotificationDetails = false;
        this.notificationType = null;
        applyAttributes(context, attributeSet, 0, 0);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PreferenceSubPage(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(attributeSet, "attributeSet");
        this.pageResource = 0;
        this.pageNotificationDetails = false;
        this.notificationType = null;
        applyAttributes(context, attributeSet, i, 0);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PreferenceSubPage(Context context, AttributeSet attributeSet, int i, int i2) {
        super(context, attributeSet, i, i2);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(attributeSet, "attributeSet");
        this.pageResource = 0;
        this.pageNotificationDetails = false;
        this.notificationType = null;
        applyAttributes(context, attributeSet, i, i2);
    }

    private final void applyAttributes(Context context, AttributeSet attributeSet, int i, int i2) {
        TypedArray obtainStyledAttributes = context.getTheme().obtainStyledAttributes(attributeSet, R.styleable.PreferenceSubPage, i, i2);
        Intrinsics.checkNotNullExpressionValue(obtainStyledAttributes, "obtainStyledAttributes(...)");
        try {
            this.pageResource = obtainStyledAttributes.getResourceId(2, this.pageResource);
            this.pageNotificationDetails = obtainStyledAttributes.getBoolean(1, this.pageNotificationDetails);
            String string = obtainStyledAttributes.getString(0);
            if (string != null) {
                try {
                    this.notificationType = NotificationType.valueOf(string);
                } catch (Exception e) {
                    this.notificationType = null;
                }
            }
            obtainStyledAttributes.recycle();
        } catch (Throwable th) {
            obtainStyledAttributes.recycle();
            throw th;
        }
    }

    public final NotificationType getNotificationType() {
        if (this.pageNotificationDetails) {
            return this.notificationType;
        }
        return null;
    }

    public final int getPageResource() {
        return this.pageResource;
    }

    @Override // androidx.preference.Preference
    public CharSequence getSummary() {
        String notificationSummary;
        if (!this.pageNotificationDetails || this.notificationType == null) {
            return super.getSummary();
        }
        NotificationChannels notificationChannels = NotificationChannels.INSTANCE.getInstance();
        if (notificationChannels.areNotificationsSystemControlled()) {
            NotificationType notificationType = this.notificationType;
            Intrinsics.checkNotNull(notificationType);
            NotificationChannels.Channel channel = notificationChannels.getChannelByType(notificationType);
            if (channel != null) {
                Context context = getContext();
                Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
                notificationSummary = notificationChannels.getNotificationSummary(context, channel);
            } else {
                notificationSummary = null;
            }
            return notificationSummary != null ? notificationSummary : super.getSummary();
        }
        NotificationType notificationType2 = this.notificationType;
        Intrinsics.checkNotNull(notificationType2);
        NotificationSettings notificationSettings = new NotificationSettings(notificationType2);
        SharedPreferences sharedPreferences = getSharedPreferences();
        Intrinsics.checkNotNull(sharedPreferences);
        notificationSettings.Load(sharedPreferences);
        Context context2 = getContext();
        Intrinsics.checkNotNullExpressionValue(context2, "getContext(...)");
        return notificationSettings.getSummary$app_debug(context2);
    }
}
