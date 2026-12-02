package org.webrtc;

import com.google.vr.cardboard.VrSettingsProviderContract;
import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: ResolutionAdjustment.kt */
/* JADX INFO: loaded from: classes22.dex */
@Metadata(d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\n\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0011\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0006\u0010\u0007j\u0002\b\bj\u0002\b\tj\u0002\b\nj\u0002\b\u000bj\u0002\b\f¨\u0006\r"}, d2 = {"Lorg/webrtc/ResolutionAdjustment;", "", VrSettingsProviderContract.SETTING_VALUE_KEY, "", "<init>", "(Ljava/lang/String;II)V", "getValue", "()I", "NONE", "MULTIPLE_OF_2", "MULTIPLE_OF_4", "MULTIPLE_OF_8", "MULTIPLE_OF_16", "stream-webrtc-android_release"}, k = 1, mv = {2, 0, 0}, xi = 48)
public enum ResolutionAdjustment {
    NONE(1),
    MULTIPLE_OF_2(2),
    MULTIPLE_OF_4(4),
    MULTIPLE_OF_8(8),
    MULTIPLE_OF_16(16);

    private final int value;
    private static final /* synthetic */ ResolutionAdjustment[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    ResolutionAdjustment(int value) {
        this.value = value;
    }

    public final int getValue() {
        return this.value;
    }

    public static EnumEntries<ResolutionAdjustment> getEntries() {
        return $ENTRIES;
    }
}
