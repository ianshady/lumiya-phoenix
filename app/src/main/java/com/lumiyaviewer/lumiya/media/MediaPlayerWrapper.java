package com.lumiyaviewer.lumiya.media;

import kotlin.text.KtTextDefaults;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import com.lumiyaviewer.lumiya.Debug;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: MediaPlayerWrapper.kt */
/* JADX INFO: loaded from: classes14.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\f\u0018\u00002\u00020\u00012\u00020\u00022\u00020\u00032\u00020\u0004B\u0005¢\u0006\u0002\u0010\u0005J \u0010\u0017\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u0018\u001a\u00020\u00132\u0006\u0010\u0019\u001a\u00020\u0013H\u0016J \u0010\u001a\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\u0018\u001a\u00020\u00132\u0006\u0010\u0019\u001a\u00020\u0013H\u0016J\u0010\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u000bH\u0016J\u0006\u0010\u001e\u001a\u00020\u001cJ\u000e\u0010\u001f\u001a\u00020\u001c2\u0006\u0010 \u001a\u00020\rJ\u0006\u0010!\u001a\u00020\u001cJ\u0006\u0010\"\u001a\u00020\u001cJ\b\u0010#\u001a\u00020\u001cH\u0016J\b\u0010$\u001a\u00020\u001cH\u0002J\u000e\u0010%\u001a\u00020\u001c2\u0006\u0010&\u001a\u00020\u0007J\u0006\u0010'\u001a\u00020\u001cR\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006("}, d2 = {"Lcom/lumiyaviewer/lumiya/media/MediaPlayerWrapper;", "Ljava/lang/Runnable;", "Landroid/media/MediaPlayer$OnErrorListener;", "Landroid/media/MediaPlayer$OnInfoListener;", "Landroid/media/MediaPlayer$OnPreparedListener;", "()V", "currentVolume", "", "isPaused", "", "mediaPlayer", "Landroid/media/MediaPlayer;", "mediaURL", "", "mustExit", "mustPlay", "reconnectAtMs", "", "reconnectCount", "", "reconnectDelayMs", "workingThread", "Ljava/lang/Thread;", "onError", "what", "extra", "onInfo", "onPrepared", "", "mp", "pause", "play", "str", "release", "resume", "run", "scheduleReconnect", "setVolume", "vol", "stop", "app_debug"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MediaPlayerWrapper implements Runnable, MediaPlayer.OnErrorListener, MediaPlayer.OnInfoListener, MediaPlayer.OnPreparedListener {
    private volatile boolean isPaused;
    private MediaPlayer mediaPlayer;
    private volatile boolean mustExit;
    private volatile boolean mustPlay;
    private volatile long reconnectAtMs;
    private volatile int reconnectCount;
    private Thread workingThread;
    private volatile String mediaURL = "";
    private volatile float currentVolume = 1.0f;
    private volatile long reconnectDelayMs = 1000;

    @Override // android.media.MediaPlayer.OnErrorListener
    public boolean onError(MediaPlayer mediaPlayer, int what, int extra) {
        Intrinsics.checkNotNullParameter(mediaPlayer, "mediaPlayer");
        Debug.Log("MediaPlayerWrapper: onError: what = " + what + ", extra = " + extra);
        scheduleReconnect();
        return true;
    }

    private final void scheduleReconnect() {
        synchronized (this) {
            if (!this.mustExit && this.mustPlay) {
                if (!(this.mediaURL.length() == 0)) {
                    this.reconnectCount++;
                    long delay = this.reconnectDelayMs;
                    this.reconnectAtMs = System.currentTimeMillis() + delay;
                    Debug.Log("MediaPlayerWrapper: stream lost (error #" + this.reconnectCount + "), reconnecting in " + delay + " ms");
                    this.reconnectDelayMs = RangesKt.coerceAtMost(((long) 2) * delay, 30000L);
                    Intrinsics.checkNotNull(this, "null cannot be cast to non-null type java.lang.Object");
                    notify();
                    Unit unit = Unit.INSTANCE;
                }
            }
        }
    }

    @Override // android.media.MediaPlayer.OnInfoListener
    public boolean onInfo(MediaPlayer mediaPlayer, int what, int extra) {
        Intrinsics.checkNotNullParameter(mediaPlayer, "mediaPlayer");
        Debug.Log("MediaPlayerWrapper: onInfo: what = " + what + ", extra = " + extra);
        return false;
    }

    @Override // android.media.MediaPlayer.OnPreparedListener
    public void onPrepared(MediaPlayer mp) {
        Intrinsics.checkNotNullParameter(mp, "mp");
        Debug.Log("MediaPlayerWrapper: prepared, starting playback with volume " + this.currentVolume);
        this.reconnectAtMs = 0L;
        this.reconnectDelayMs = 1000L;
        this.reconnectCount = 0;
        try {
            mp.setVolume(this.currentVolume, this.currentVolume);
            if (!this.isPaused) {
                mp.start();
            }
        } catch (Exception e) {
            Debug.Log("MediaPlayerWrapper: Error starting onPrepared: " + e.getMessage());
        }
    }

    public final void play(String str) {
        Intrinsics.checkNotNullParameter(str, "str");
        synchronized (this) {
            if (this.mustExit) {
                return;
            }
            this.mustPlay = true;
            this.mustExit = false;
            this.isPaused = false;
            this.reconnectAtMs = 0L;
            this.reconnectDelayMs = 1000L;
            this.reconnectCount = 0;
            String trim = StringsKt.trim((CharSequence) str).toString();
            String lowerCase = trim.toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            if (KtTextDefaults.startsWith$default(lowerCase, "http://", false, 2, (Object) null)) {
                StringBuilder sbAppend = new StringBuilder().append("http://");
                String strSubstring = trim.substring(7);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                trim = sbAppend.append(strSubstring).toString();
            } else {
                String lowerCase2 = trim.toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                if (KtTextDefaults.startsWith$default(lowerCase2, "https://", false, 2, (Object) null)) {
                    StringBuilder sbAppend2 = new StringBuilder().append("https://");
                    String strSubstring2 = trim.substring(8);
                    Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
                    trim = sbAppend2.append(strSubstring2).toString();
                }
            }
            this.mediaURL = trim;
            if (this.workingThread == null) {
                this.workingThread = new Thread(this);
                Thread thread = this.workingThread;
                Intrinsics.checkNotNull(thread);
                thread.start();
            }
            Intrinsics.checkNotNull(this, "null cannot be cast to non-null type java.lang.Object");
            notify();
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void pause() {
        synchronized (this) {
            boolean z = true;
            this.isPaused = true;
            try {
                MediaPlayer mediaPlayer = this.mediaPlayer;
                if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
                    z = false;
                }
                if (z) {
                    MediaPlayer mediaPlayer2 = this.mediaPlayer;
                    if (mediaPlayer2 != null) {
                        mediaPlayer2.pause();
                    }
                    Debug.Log("MediaPlayerWrapper: paused playback");
                }
            } catch (Exception e) {
                Debug.Log("MediaPlayerWrapper: Error pausing playback: " + e.getMessage());
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void resume() {
        synchronized (this) {
            this.isPaused = false;
            try {
                if (this.mediaPlayer != null) {
                    MediaPlayer mediaPlayer = this.mediaPlayer;
                    Intrinsics.checkNotNull(mediaPlayer);
                    if (!mediaPlayer.isPlaying()) {
                        MediaPlayer mediaPlayer2 = this.mediaPlayer;
                        if (mediaPlayer2 != null) {
                            mediaPlayer2.start();
                        }
                        Debug.Log("MediaPlayerWrapper: resumed playback");
                    }
                }
            } catch (Exception e) {
                Debug.Log("MediaPlayerWrapper: Error resuming playback: " + e.getMessage());
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void setVolume(float vol) {
        synchronized (this) {
            this.currentVolume = RangesKt.coerceIn(vol, 0.0f, 1.0f);
            try {
                MediaPlayer mediaPlayer = this.mediaPlayer;
                if (mediaPlayer != null) {
                    mediaPlayer.setVolume(this.currentVolume, this.currentVolume);
                }
                Debug.Log("MediaPlayerWrapper: setVolume to " + this.currentVolume);
            } catch (Exception e) {
                Debug.Log("MediaPlayerWrapper: Error setting volume: " + e.getMessage());
            }
            Unit unit = Unit.INSTANCE;
        }
    }

    public final void release() {
        synchronized (this) {
            this.mustPlay = false;
            this.mustExit = true;
            this.isPaused = false;
            this.reconnectAtMs = 0L;
            this.mediaURL = "";
            this.workingThread = null;
            Intrinsics.checkNotNull(this, "null cannot be cast to non-null type java.lang.Object");
            notify();
            Unit unit = Unit.INSTANCE;
        }
    }

    @Override // java.lang.Runnable
    public void run() {
        Debug.Log("MediaPlayerWrapper: working thread started");
        while (!this.mustExit) {
            long retryInMs = this.mustPlay ? this.reconnectAtMs - System.currentTimeMillis() : 0L;
            if (retryInMs > 0) {
                synchronized (this) {
                    try {
                        Intrinsics.checkNotNull(this, "null cannot be cast to non-null type java.lang.Object");
                        wait(retryInMs);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    Unit unit = Unit.INSTANCE;
                }
            } else {
                if (this.mustPlay) {
                    Debug.Log("MediaPlayerWrapper: working thread must play, URL = " + this.mediaURL);
                    MediaPlayer mediaPlayer = this.mediaPlayer;
                    if (mediaPlayer != null) {
                        mediaPlayer.release();
                    }
                    this.mediaPlayer = null;
                    MediaPlayer mp = new MediaPlayer();
                    mp.setAudioAttributes(new AudioAttributes.Builder().setContentType(2).setUsage(1).build());
                    mp.setOnErrorListener(this);
                    mp.setOnInfoListener(this);
                    mp.setOnPreparedListener(this);
                    this.mediaPlayer = mp;
                    boolean opened = true;
                    try {
                        mp.setDataSource(this.mediaURL);
                    } catch (Exception e2) {
                        Debug.Log("MediaPlayerWrapper: Failed to set data source to " + this.mediaURL);
                        e2.printStackTrace();
                        opened = false;
                        scheduleReconnect();
                    }
                    if (opened) {
                        try {
                            mp.prepareAsync();
                        } catch (Exception e3) {
                            Debug.Log("MediaPlayerWrapper: PrepareAsync exception while playing " + this.mediaURL);
                            e3.printStackTrace();
                            scheduleReconnect();
                        }
                    }
                } else {
                    Debug.Log("MediaPlayerWrapper: working thread must stop playing");
                    MediaPlayer mediaPlayer2 = this.mediaPlayer;
                    if (mediaPlayer2 != null) {
                        mediaPlayer2.release();
                    }
                    this.mediaPlayer = null;
                }
                Debug.Log("MediaPlayerWrapper: working thread waiting");
                synchronized (this) {
                    try {
                        long pendingMs = this.reconnectAtMs - System.currentTimeMillis();
                        if (!this.mustPlay || pendingMs <= 0) {
                            Intrinsics.checkNotNull(this, "null cannot be cast to non-null type java.lang.Object");
                            wait();
                        } else {
                            Intrinsics.checkNotNull(this, "null cannot be cast to non-null type java.lang.Object");
                            wait(pendingMs);
                        }
                    } catch (InterruptedException e4) {
                        e4.printStackTrace();
                    }
                    Unit unit2 = Unit.INSTANCE;
                }
                Debug.Log("MediaPlayerWrapper: working thread wake up");
            }
        }
        Debug.Log("MediaPlayerWrapper: working thread exiting");
        MediaPlayer mediaPlayer3 = this.mediaPlayer;
        if (mediaPlayer3 != null) {
            mediaPlayer3.release();
        }
        this.mediaPlayer = null;
    }

    public final void stop() {
        synchronized (this) {
            if (this.mustExit) {
                return;
            }
            this.mustPlay = false;
            this.isPaused = false;
            this.reconnectAtMs = 0L;
            this.mediaURL = "";
            Intrinsics.checkNotNull(this, "null cannot be cast to non-null type java.lang.Object");
            notify();
            Unit unit = Unit.INSTANCE;
        }
    }
}
