package com.lumiyaviewer.lumiya.voice.common.model;

import kotlin.Metadata;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;

/* JADX INFO: compiled from: VoiceAudioDevice.kt */
/* JADX INFO: loaded from: classes21.dex */
@Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005¨\u0006\u0006"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceAudioDevice;", "", "(Ljava/lang/String;I)V", "Default", "Loudspeaker", "Bluetooth", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public enum VoiceAudioDevice {
    Default,
    Loudspeaker,
    Bluetooth;

    private static final /* synthetic */ VoiceAudioDevice[] $VALUES = values();
    private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries($VALUES);

    public static EnumEntries<VoiceAudioDevice> getEntries() {
        return $ENTRIES;
    }
}
