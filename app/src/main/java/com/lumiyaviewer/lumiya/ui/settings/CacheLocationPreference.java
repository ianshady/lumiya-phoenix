package com.lumiyaviewer.lumiya.ui.settings;

import kotlin.text.KtTextDefaults;

import android.content.Context;
import android.util.AttributeSet;
import androidx.preference.Preference;
import com.google.common.base.Strings;
import com.lumiyaviewer.lumiya.phoenix.R;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: CacheLocationPreference.kt */
/* JADX INFO: loaded from: classes8.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\r\n\u0002\b\u0002\u0018\u0000 \f2\u00020\u0001:\u0001\fB/\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\b\b\u0002\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\b\u0010\n\u001a\u00020\u000bH\u0016¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/CacheLocationPreference;", "Landroidx/preference/Preference;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "defStyleRes", "(Landroid/content/Context;Landroid/util/AttributeSet;II)V", "getSummary", "", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CacheLocationPreference extends Preference {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public CacheLocationPreference(Context context) {
        this(context, null, 0, 0, 14, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public CacheLocationPreference(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 0, 12, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public CacheLocationPreference(Context context, AttributeSet attributeSet, int i) {
        this(context, attributeSet, i, 0, 8, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    @JvmStatic
    public static final String makeDisplayableCacheLocation(String str) {
        return INSTANCE.makeDisplayableCacheLocation(str);
    }

    public /* synthetic */ CacheLocationPreference(Context context, AttributeSet attributeSet, int i, int i2, int i3, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i3 & 2) != 0 ? null : attributeSet, (i3 & 4) != 0 ? R.attr.preferenceStyle : i, (i3 & 8) != 0 ? 0 : i2);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public CacheLocationPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    @Override // androidx.preference.Preference
    public CharSequence getSummary() {
        String persistedString = getPersistedString(null);
        if (Strings.isNullOrEmpty(persistedString)) {
            String string = getContext().getString(R.string.default_cache_location);
            Intrinsics.checkNotNull(string);
            return string;
        }
        Companion companion = INSTANCE;
        Intrinsics.checkNotNull(persistedString);
        return companion.makeDisplayableCacheLocation(persistedString);
    }

    /* JADX INFO: compiled from: CacheLocationPreference.kt */
    @Metadata(d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0004H\u0007¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/ui/settings/CacheLocationPreference$Companion;", "", "()V", "makeDisplayableCacheLocation", "", "path", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final String makeDisplayableCacheLocation(String path) {
            Intrinsics.checkNotNullParameter(path, "path");
            String str = path;
            int androidIndex = KtTextDefaults.indexOf$default((CharSequence) str, "/Android", 0, false, 6, (Object) null);
            if (androidIndex >= 0) {
                String strSubstring = str.substring(0, androidIndex);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                str = strSubstring;
            }
            int packageIndex = KtTextDefaults.indexOf$default((CharSequence) str, "/com.lumiyaviewer.lumiya", 0, false, 6, (Object) null);
            if (packageIndex < 0) {
                return str;
            }
            String strSubstring2 = str.substring(0, packageIndex);
            Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
            return strSubstring2;
        }
    }
}
