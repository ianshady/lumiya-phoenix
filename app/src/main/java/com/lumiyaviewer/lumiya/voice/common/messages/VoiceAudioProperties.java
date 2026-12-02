package com.lumiyaviewer.lumiya.voice.common.messages;

import com.lumiyaviewer.lumiya.voice.common.model.VoiceBluetoothState;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: VoiceAudioProperties.kt */
/* JADX INFO: loaded from: classes19.dex */
@Metadata(d1 = {"\u0000\u001e\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u001d\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bR\u0010\u0010\u0006\u001a\u00020\u00078\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0002\u001a\u00020\u00038\u0006X\u0087\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0004\u001a\u00020\u00058\u0006X\u0087\u0004¢\u0006\u0002\n\u0000¨\u0006\t"}, d2 = {"Lcom/lumiyaviewer/lumiya/voice/common/messages/VoiceAudioProperties;", "", "speakerVolume", "", "speakerphoneOn", "", "bluetoothState", "Lcom/lumiyaviewer/lumiya/voice/common/model/VoiceBluetoothState;", "(FZLcom/lumiyaviewer/lumiya/voice/common/model/VoiceBluetoothState;)V", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class VoiceAudioProperties {
    public final VoiceBluetoothState bluetoothState;
    public final float speakerVolume;
    public final boolean speakerphoneOn;

    public VoiceAudioProperties(float speakerVolume, boolean speakerphoneOn, VoiceBluetoothState bluetoothState) {
        Intrinsics.checkNotNullParameter(bluetoothState, "bluetoothState");
        this.speakerVolume = speakerVolume;
        this.speakerphoneOn = speakerphoneOn;
        this.bluetoothState = bluetoothState;
    }
}
