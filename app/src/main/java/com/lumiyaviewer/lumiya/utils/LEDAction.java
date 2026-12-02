package com.lumiyaviewer.lumiya.utils;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LEDAction.kt */
/* JADX INFO: loaded from: classes18.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\u000e\n\u0002\b\t\b\u0086\u0081\u0002\u0018\u0000 \u000b2\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u000bB\u000f\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\n¨\u0006\f"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/LEDAction;", "", "preferenceValue", "", "(Ljava/lang/String;ILjava/lang/String;)V", "getPreferenceValue", "()Ljava/lang/String;", "None", "Slow", "Fast", "Always", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum LEDAction {
    None("none"),
    Slow("slow"),
    Fast("fast"),
    Always("always");

    private final String preferenceValue;
    private static final /* synthetic */ LEDAction[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);

    @JvmStatic
    public static final LEDAction getByPreferenceString(String str) {
        return INSTANCE.getByPreferenceString(str);
    }

    public static EnumEntries<LEDAction> getEntries() {
        return $ENTRIES;
    }

    @JvmStatic
    public static final LEDAction[] valuesCustom() {
        return INSTANCE.valuesCustom();
    }

    LEDAction(String preferenceValue) {
        this.preferenceValue = preferenceValue;
    }

    public final String getPreferenceValue() {
        return this.preferenceValue;
    }

    /* JADX INFO: compiled from: LEDAction.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0012\u0010\u0003\u001a\u00020\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\u0007J\u0013\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\u00040\bH\u0007¢\u0006\u0002\u0010\t¨\u0006\n"}, d2 = {"Lcom/lumiyaviewer/lumiya/utils/LEDAction$Companion;", "", "()V", "getByPreferenceString", "Lcom/lumiyaviewer/lumiya/utils/LEDAction;", "str", "", "valuesCustom", "", "()[Lcom/lumiyaviewer/lumiya/utils/LEDAction;", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        @JvmStatic
        public final LEDAction getByPreferenceString(String str) {
            for (LEDAction action : valuesCustom()) {
                if (Intrinsics.areEqual(action.getPreferenceValue(), str)) {
                    return action;
                }
            }
            return LEDAction.None;
        }

        @JvmStatic
        public final LEDAction[] valuesCustom() {
            return LEDAction.values();
        }
    }
}
