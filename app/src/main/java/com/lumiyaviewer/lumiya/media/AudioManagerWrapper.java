package com.lumiyaviewer.lumiya.media;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Handler;
import com.lumiyaviewer.lumiya.Debug;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import org.webrtc.MediaStreamTrack;

/* JADX INFO: compiled from: AudioManagerWrapper.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0004\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\r\u001a\u00020\u000eJ\u0010\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\fH\u0016J\u0006\u0010\u0011\u001a\u00020\u0012J\u0016\u0010\u0013\u001a\u00020\u000e2\u0006\u0010\u0014\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fR\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/lumiyaviewer/lumiya/media/AudioManagerWrapper;", "Landroid/media/AudioManager$OnAudioFocusChangeListener;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "audioFocusRequest", "Landroid/media/AudioFocusRequest;", "audioManager", "Landroid/media/AudioManager;", "mHandler", "Landroid/os/Handler;", "msgCode", "", "abandonAudioFocus", "", "onAudioFocusChange", "focusChange", "requestAudioFocus", "", "setHandler", "handler", "Companion", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AudioManagerWrapper implements AudioManager.OnAudioFocusChangeListener {
    public static final int AUDIOFOCUS_GAIN = 1;
    public static final int AUDIOFOCUS_GAIN_TRANSIENT = 2;
    public static final int AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK = 3;
    public static final int AUDIOFOCUS_LOSS = -1;
    public static final int AUDIOFOCUS_LOSS_TRANSIENT = -2;
    public static final int AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK = -3;
    public static final int AUDIOFOCUS_REQUEST_FAILED = 0;
    public static final int AUDIOFOCUS_REQUEST_GRANTED = 1;
    private AudioFocusRequest audioFocusRequest;
    private final AudioManager audioManager;
    private Handler mHandler;
    private int msgCode;

    public AudioManagerWrapper(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        Object systemService = context.getSystemService(MediaStreamTrack.AUDIO_TRACK_KIND);
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
        this.audioManager = (AudioManager) systemService;
    }

    @Override // android.media.AudioManager.OnAudioFocusChangeListener
    public void onAudioFocusChange(int focusChange) {
        Handler handler = this.mHandler;
        if (handler != null) {
            Handler handler2 = this.mHandler;
            Intrinsics.checkNotNull(handler2);
            handler.sendMessage(handler2.obtainMessage(this.msgCode, focusChange, 0));
        }
    }

    public final void abandonAudioFocus() {
        Debug.Log("AudioManagerWrapper: abandoning audio focus");
        try {
            AudioFocusRequest request = this.audioFocusRequest;
            if (request != null) {
                this.audioManager.abandonAudioFocusRequest(request);
                this.audioFocusRequest = null;
            }
        } catch (Exception e) {
            Debug.Log("AudioManagerWrapper: error abandoning audio focus: " + e.getMessage());
        }
    }

    public final boolean requestAudioFocus() {
        Debug.Log("AudioManagerWrapper: requesting audio focus");
        try {
            AudioAttributes audioAttributes = new AudioAttributes.Builder().setUsage(1).setContentType(2).build();
            // Build 9.24: setWillPauseWhenDucked(true) opts out
            // of Android's automatic ducking. Without it the
            // system ducks this stream itself, with no callback,
            // whenever a transient-may-duck requester appears --
            // and voice activity cycling that requester made
            // land music pulse normal/super-low while voice was
            // on. With it, duck requests arrive as
            // AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK callbacks and
            // StreamingMediaService decides: no duck for our own
            // voice (Firestorm parity), one steady relative duck
            // for external requesters.
            abandonAudioFocus();
            AudioFocusRequest focusRequest = new AudioFocusRequest.Builder(1).setAudioAttributes(audioAttributes).setAcceptsDelayedFocusGain(false).setWillPauseWhenDucked(true).setOnAudioFocusChangeListener(this).build();
            this.audioFocusRequest = focusRequest;
            int res = this.audioManager.requestAudioFocus(focusRequest);
            if (res == 1) {
                return true;
            }
            return false;
        } catch (Exception e) {
            Debug.Log("AudioManagerWrapper: error requesting audio focus: " + e.getMessage());
            return true;
        }
    }

    public final void setHandler(Handler handler, int msgCode) {
        Intrinsics.checkNotNullParameter(handler, "handler");
        this.mHandler = handler;
        this.msgCode = msgCode;
    }
}
