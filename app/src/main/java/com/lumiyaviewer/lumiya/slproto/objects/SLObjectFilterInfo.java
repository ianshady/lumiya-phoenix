package com.lumiyaviewer.lumiya.slproto.objects;

import kotlin.text.KtTextDefaults;

import java.util.Locale;
import kotlin.Metadata;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SLObjectFilterInfo.kt */
/* JADX INFO: loaded from: classes20.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0007\b&\u0018\u0000 \u00122\u00020\u0001:\u0001\u0012B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\u0010\u0010\u0005\u001a\u00020\u00062\b\u0010\u0007\u001a\u0004\u0018\u00010\u0004J\u001e\u0010\b\u001a\u00020\u00062\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u0006J\b\u0010\u000e\u001a\u00020\fH&J\b\u0010\u000f\u001a\u00020\u0006H&J\b\u0010\u0010\u001a\u00020\u0006H&J\b\u0010\u0011\u001a\u00020\u0006H&¨\u0006\u0013"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectFilterInfo;", "", "()V", "filterText", "", "nameMatches", "", "str", "objectMatches", "sLObjectInfo", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectInfo;", "f", "", "z", "range", "showAttachments", "showNonDescriptive", "showNonTouchable", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public abstract class SLObjectFilterInfo {

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final SLObjectFilterInfo create() {
        return INSTANCE.create();
    }

    @JvmStatic
    public static final SLObjectFilterInfo create(String str, boolean z, boolean z2, boolean z3, float f) {
        return INSTANCE.create(str, z, z2, z3, f);
    }

    /* JADX INFO: renamed from: filterText */
    public abstract String getFilterTextValue();

    /* JADX INFO: renamed from: range */
    public abstract float getRange();

    /* JADX INFO: renamed from: showAttachments */
    public abstract boolean getShowAttachments();

    /* JADX INFO: renamed from: showNonDescriptive */
    public abstract boolean getShowNonDescriptive();

    /* JADX INFO: renamed from: showNonTouchable */
    public abstract boolean getShowNonTouchable();

    public final boolean nameMatches(String str) {
        if (str == null) {
            return false;
        }
        String filterText = getFilterTextValue();
        if (filterText.length() != 0) {
            String lowerCase = str.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            String lowerCase2 = filterText.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
            if (!KtTextDefaults.contains$default((CharSequence) lowerCase, (CharSequence) lowerCase2, false, 2, (Object) null)) {
                return false;
            }
        }
        if (getShowNonDescriptive()) {
            return true;
        }
        return (Intrinsics.areEqual(str, "Object") || Intrinsics.areEqual(str, "(loading)") || Intrinsics.areEqual(str, "")) ? false : true;
    }

    public final boolean objectMatches(SLObjectInfo sLObjectInfo, float f, boolean z) {
        Intrinsics.checkNotNullParameter(sLObjectInfo, "sLObjectInfo");
        if (z && !getShowAttachments()) {
            return false;
        }
        if (!getShowNonTouchable() && !sLObjectInfo.isTouchable()) {
            return false;
        }
        if (getRange() > 0.0f) {
            return !Float.isNaN(f) && f <= getRange();
        }
        return true;
    }

    /* JADX INFO: compiled from: SLObjectFilterInfo.kt */
    @Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007J0\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\b2\u0006\u0010\u000b\u001a\u00020\fH\u0007¨\u0006\r"}, d2 = {"Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectFilterInfo$Companion;", "", "()V", "create", "Lcom/lumiyaviewer/lumiya/slproto/objects/SLObjectFilterInfo;", "str", "", "z", "", "z2", "z3", "f", "", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final SLObjectFilterInfo create() {
            return new AutoValue_SLObjectFilterInfo("", false, false, false, 0.0f);
        }

        @JvmStatic
        public final SLObjectFilterInfo create(String str, boolean z, boolean z2, boolean z3, float f) {
            Intrinsics.checkNotNullParameter(str, "str");
            return new AutoValue_SLObjectFilterInfo(str, z, z2, z3, f);
        }
    }
}
